package com.zebra.rfid.demo.sdksample;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.uk.tsl.rfid.asciiprotocol.AsciiCommander;
import com.uk.tsl.rfid.asciiprotocol.commands.AbortCommand;
import com.uk.tsl.rfid.asciiprotocol.commands.InventoryCommand;
import com.uk.tsl.rfid.asciiprotocol.commands.WriteSingleTransponderCommand;
import com.uk.tsl.rfid.asciiprotocol.commands.BarcodeCommand;
import com.uk.tsl.rfid.asciiprotocol.device.Reader;
import com.uk.tsl.rfid.asciiprotocol.device.ReaderManager;
import com.uk.tsl.rfid.asciiprotocol.enumerations.Databank;
import com.uk.tsl.rfid.asciiprotocol.enumerations.QuerySession;
import com.uk.tsl.rfid.asciiprotocol.enumerations.TriState;
import com.uk.tsl.rfid.asciiprotocol.responders.LoggerResponder;
import com.uk.tsl.rfid.asciiprotocol.responders.IBarcodeReceivedDelegate;

import com.zebra.rfid.demo.sdksample.core.IRfidService;
import com.zebra.rfid.demo.sdksample.core.RfidCallback;
import com.zebra.rfid.demo.sdksample.core.TagRead;



//principal responsavel pelo funcionamento do app
public class TSLRFIDService implements IRfidService {

    private static final String TAG = "TSL_SERVICE";
    private Context context;
    private RfidCallback callback;
    private AsciiCommander commander;
    private ReaderManager readerManager;
    private InventoryCommand inventoryCommand;
    private BarcodeCommand barcodeCommand;
    private Reader reader;

    @Override
    public void initialize(Context context) {   //Inicialização do sistema/conexão com o leitor
        this.context = context;
        try {
            ReaderManager.create(context);
            readerManager = ReaderManager.sharedInstance();
            commander = new AsciiCommander(context, new Handler(Looper.getMainLooper()));
            commander.addResponder(new LoggerResponder());

            readerManager.updateList();

            if (readerManager.getReaderList() != null && readerManager.getReaderList().list().size() > 0) {
                reader = readerManager.getReaderList().list().get(0);
                reader.connect();
                commander.setReader(reader);
                setupTrigger();
                if (callback != null) callback.onStatusChanged("Leitor conectado");
            } else {
                if (callback != null) callback.onError("Nenhum leitor encontrado");
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro initialize: " + e.getMessage());
        }
    }

    public void setupTrigger() {  //configura o comportamento dos sensores de RFID e código de barras;

        inventoryCommand = new InventoryCommand();
        inventoryCommand.setResetParameters(TriState.YES);
        inventoryCommand.setQuerySession(QuerySession.SESSION_0);
        inventoryCommand.setIncludeTransponderRssi(TriState.YES);

        inventoryCommand.setTransponderReceivedDelegate((transponder, moreAvailable) -> {
            if (callback != null) callback.onTagRead(new TagRead(transponder.getEpc()));
        });
        commander.addResponder(inventoryCommand);


        barcodeCommand = new BarcodeCommand();

        barcodeCommand.setBarcodeReceivedDelegate(new IBarcodeReceivedDelegate() {
            @Override
            public void barcodeReceived(String barcode) {
                if (callback != null && barcode != null) {
                    callback.onBarcodeRead(barcode.trim());
                }
            }
        });
        commander.addResponder(barcodeCommand);
    }

    @Override
    public void scanBarcode() {  //leitura de código de barras
        if (commander != null && commander.getReader() != null) {

            commander.executeCommand(new BarcodeCommand());
        }
    }

    @Override
    public void setCallback(RfidCallback callback) {  //registra o objeto que receberá as notificações do leitor
        this.callback = callback;
    }

    @Override
    public String connect() { //realiza a conexão entre o aplicativo e o leitor RFID
        if (reader != null) {
            reader.connect();
            commander.setReader(reader);
            return "Conectado";
        }
        return "Falha conexão";
    }

    @Override
    public void startInventory() { //inicia a leitura de tags (inventario)
        if (commander != null && commander.getReader() != null) {
            commander.executeCommand(inventoryCommand);
            if (callback != null) callback.onStatusChanged("Varredura Ativa");
        }
    }

    @Override
    public void stopInventory() {  //nterrompe o processo de leitura das tags
        try {
            if (commander != null) {
                commander.executeCommand(new AbortCommand());
                if (callback != null) {
                    callback.onStatusChanged("Leitor Pronto / Parado");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro ao parar: " + e.getMessage());
        }
    }

    @Override
    public String writeICoreTag(String sku, String serial) { //realiza a gravação de dados em uma tag RFID no padrão EPC
        try {
            if (commander != null) {
                commander.executeCommand(new AbortCommand());
                Thread.sleep(100);

                String hexData = com.zebra.rfid.demo.sdksample.Encode.ICoreEncoder.generateEpc(sku, serial);
                byte[] dataToWrite = hexStringToByteArray(hexData);

                WriteSingleTransponderCommand writeCommand = new WriteSingleTransponderCommand();
                writeCommand.setBank(Databank.ELECTRONIC_PRODUCT_CODE);
                writeCommand.setOffset(2);
                writeCommand.setData(dataToWrite);

                int lengthInWords = dataToWrite.length / 2;
                Log.d(
                        "RFID_WRITE",
                        "Bytes=" + dataToWrite.length +
                                " Words=" + lengthInWords
                );
                writeCommand.setLength(lengthInWords);

                Log.d(
                        "RFID_WRITE",
                        "SKU=" + sku +
                                " Serial=" + serial +
                                " EPC=" + hexData
                );

                commander.executeCommand(writeCommand);
                return "Enviando comando (Length: " + lengthInWords + ")...";
            }
            return "Comandante não inicializado";
        } catch (Exception e) {
            return "Erro: " + e.getMessage();
        }
    }

    private byte[] hexStringToByteArray(String s) { //conversão de hexa para array de bytes
        int len = s.length();
        if (len % 2 != 0) {
            s = "0" + s;
            len++;
        }
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }

    @Override
    public void disconnect() {
        if (reader != null) reader.disconnect();
    }  // encerra conexão

    @Override
    public void destroy() {  //limpesa de recursos;
        disconnect();
        if (commander != null) commander.clearResponders();
    }
}