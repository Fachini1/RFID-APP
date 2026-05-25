    package com.zebra.rfid.demo.sdksample;
    import android.util.Log;
    import android.Manifest;
    import android.content.pm.PackageManager;
    import android.os.Build;
    import android.os.Bundle;
    import android.view.View;
    import android.widget.EditText;
    import android.widget.TextView;
    import android.widget.Toast;
    import java.io.File;
    import java.io.FileWriter;
    import java.io.IOException;
    import android.os.Environment;

    import androidx.annotation.NonNull;
    import androidx.appcompat.app.AppCompatActivity;
    import androidx.core.app.ActivityCompat;
    import androidx.core.content.ContextCompat;
    import androidx.recyclerview.widget.LinearLayoutManager;
    import androidx.recyclerview.widget.RecyclerView;

    import com.zebra.rfid.demo.sdksample.core.HexUtils;
    import com.zebra.rfid.demo.sdksample.core.ICoreValidator;
    import com.zebra.rfid.demo.sdksample.core.IRfidService;
    import com.zebra.rfid.demo.sdksample.core.RfidCallback;
    import com.zebra.rfid.demo.sdksample.core.TagRead;
    import com.zebra.rfid.demo.sdksample.inventory.TagItem;
    import com.zebra.rfid.demo.sdksample.ProdutoDatabaseHelper;

    import java.util.ArrayList;
    import java.util.List;

    public class MainActivity extends AppCompatActivity implements RfidCallback {

        private static final int BLUETOOTH_PERMISSION_REQUEST_CODE = 100;
        private TextView statusTextViewRFID, textrfid, scanResult;
        private EditText skuField;
        private EditText productNameField;
        private RecyclerView recyclerView;
        private TagAdapter adapter;
        private final List<TagItem> tagList = new ArrayList<>();
        private IRfidService rfidService;

        private ProdutoDatabaseHelper dbHelper;


        @Override
        protected void onCreate(Bundle savedInstanceState) {  //inicialização padrão do app quando aberto;
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_main);


            statusTextViewRFID = findViewById(R.id.textViewStatusrfid);
            textrfid = findViewById(R.id.edittextrfid);
            scanResult = findViewById(R.id.scanResult);
            skuField = findViewById(R.id.skuField);
            productNameField = findViewById(R.id.productNameField);

            dbHelper = new ProdutoDatabaseHelper(this);



            recyclerView = findViewById(R.id.recyclerTags);
            adapter = new TagAdapter(tagList);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            recyclerView.setAdapter(adapter);

            rfidService = new TSLRFIDService();
            rfidService.setCallback(this);


            checkPermissions();
        }



        private void checkPermissions() {  //permissões do app
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT}, BLUETOOTH_PERMISSION_REQUEST_CODE);
                    return;
                }
            }
            rfidService.initialize(this);
        }

        public void StartInventory(View view) {
            textrfid.setText("");
            rfidService.startInventory();
        }

        public void StopInventory(View view) {
            rfidService.stopInventory();
        }



        public void exportToCSV(View view) {  //exportação dos dados
            if (tagList.isEmpty()) {
                Toast.makeText(this, "A lista está vazia para exportar.", Toast.LENGTH_SHORT).show();
                return;
            }


            String fileName = "RFID_Export_" + (System.currentTimeMillis() / 1000) + ".csv";


            File path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File file = new File(path, fileName);

            try {
                FileWriter writer = new FileWriter(file);


                writer.append("Produto;EPC;SKU;Serial;Data\n");


                for (TagItem item : tagList) {

                    String produto =
                            dbHelper.buscarProduto(
                                    item.getSku()
                            );

                    if(produto == null){
                        produto = "Produto não cadastrado";
                    }

                    writer.append(produto).append(";");
                    writer.append(item.getEpc()).append(";");
                    writer.append(item.getSku()).append(";");
                    writer.append(item.getSerial()).append(";");
                    writer.append(new java.util.Date().toString()).append("\n");
                }

                writer.flush();
                writer.close();

                Toast.makeText(this, "Exportado para Downloads: " + fileName, Toast.LENGTH_LONG).show();

            } catch (IOException e) {
                Log.e("CSV_EXPORT", "Erro ao criar arquivo", e);
                Toast.makeText(this, "Erro ao exportar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }

        @Override
        public void onTagRead(TagRead tag) {
            runOnUiThread(() -> {

                String epc = tag.getEpc();
                Log.d("READ_DEBUG", "EPC LIDO = " + epc);

                try {
                    String decoded = HexUtils.hexToString(epc);

                    if (ICoreValidator.isValidTagFormat(decoded)) {

                        String[] parts = decoded.split("\\|");

                        String sku = parts[0].replace("IC", "");
                        String serial = parts.length > 1 ? parts[1] : "1";

                        String produto = dbHelper.buscarProduto(sku);

                        if (produto == null) {
                            produto = "Produto não cadastrado";
                        }

                        updateTagList(epc, sku, serial, produto);

                        skuField.setText(sku);

                        if (!produto.equals("Produto não cadastrado")) {
                            productNameField.setText(produto);
                        }

                        textrfid.setText(
                                "Produto: " + produto +
                                        "\nSKU: " + sku +
                                        "\nSerial: " + serial
                        );

                    } else {
                        textrfid.append("EPC Desconhecido: " + epc + "\n");
                    }

                } catch (Exception e) {
                    Log.e("RFID_ERROR", "Erro decodificação", e);
                    textrfid.append("Erro decodificação: " + epc + "\n");
                }
            });
        }



        private void updateTagList(String epc, String sku, String serial, String produto) {

            for (TagItem item : tagList) {
                if (item.getSku().equals(sku)) {

                    int qtdAtual = item.getQuantidade();
                    item.setQuantidade(qtdAtual + 1);

                    adapter.notifyDataSetChanged();
                    return;
                }
            }

            TagItem novo = new TagItem(epc, sku, serial, produto, false);
            novo.setQuantidade(1);

            tagList.add(novo);
            adapter.notifyDataSetChanged();
        }

        public void dispararLaser(View view) {
            if (rfidService != null) {
                rfidService.scanBarcode();
            }
        }

        @Override
        public void onBarcodeRead(String barcode) {

            runOnUiThread(() -> {

                skuField.setText(barcode);
                scanResult.setText("Barcode: " + barcode);

                String produtoExistente =
                        dbHelper.buscarProduto(barcode);

                if(produtoExistente != null){

                    productNameField.setText(produtoExistente);

                    Toast.makeText(
                            this,
                            "Produto encontrado: " + produtoExistente,
                            Toast.LENGTH_SHORT
                    ).show();

                } else {

                    String nomeProduto =
                            productNameField.getText().toString().trim();

                    if(nomeProduto.isEmpty()){

                        Toast.makeText(
                                this,
                                "Produto novo. Digite o nome e escaneie novamente.",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    dbHelper.salvarProduto(
                            barcode,
                            nomeProduto
                    );
                }

                String serial =
                        dbHelper.gerarProximoSerial();

                Log.d("SERIAL_DEBUG", "Serial gerado = " + serial);

                rfidService.writeICoreTag(
                        barcode,
                        serial
                );

                Toast.makeText(
                        this,
                        "Tag gravada automaticamente",
                        Toast.LENGTH_LONG
                ).show();
            });
        }

        @Override public void onTriggerChanged(boolean pressed) {}
        @Override public void onStatusChanged(String status) { runOnUiThread(() -> statusTextViewRFID.setText(status)); }
        @Override public void onError(String error) { runOnUiThread(() -> Toast.makeText(this, error, Toast.LENGTH_SHORT).show()); }
        @Override public void onTagsRead(List<TagRead> tags) { for(TagRead t : tags) onTagRead(t); }

        @Override
        protected void onDestroy() {
            super.onDestroy();
            rfidService.destroy();
        }
    }