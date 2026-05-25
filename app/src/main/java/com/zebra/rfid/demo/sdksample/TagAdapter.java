package com.zebra.rfid.demo.sdksample;

import java.util.List;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.zebra.rfid.demo.sdksample.inventory.TagItem;

// Responsável por mostrar os dados na tela (RecyclerView)
public class TagAdapter extends RecyclerView.Adapter<TagAdapter.ViewHolder> {

    private List<TagItem> tagList;

    public TagAdapter(List<TagItem> tagList) {
        this.tagList = tagList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView produto, status, quantidade;

        public ViewHolder(View view) {
            super(view);
            produto = view.findViewById(R.id.textEpc);
            status = view.findViewById(R.id.textStatus);
            quantidade = view.findViewById(R.id.textQuantidade);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tag, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        TagItem item = tagList.get(position);

        holder.produto.setText(item.getProduto());

        holder.status.setText(
                "SKU: " + item.getSku() +
                        "\nSerial: " + item.getSerial()
        );

        holder.quantidade.setText("Qtd: " + item.getQuantidade());
    }

    @Override
    public int getItemCount() {
        return tagList.size();
    }
}