package com.zebra.rfid.demo.sdksample.inventory;

// modelo de etiqueta no app (inventário)
public class TagItem {

    private String epc;
    private boolean synced;
    private String sku;
    private String serial;
    private String produto;

    // 🔥 NOVO: contador de quantidade
    private int quantidade;

    public TagItem(String epc,
                   String sku,
                   String serial,
                   String produto,
                   boolean synced) {

        this.epc = epc;
        this.sku = sku;
        this.serial = serial;
        this.produto = produto;
        this.synced = synced;

        // padrão inicial
        this.quantidade = 1;
    }

    public String getEpc() {
        return epc;
    }

    public String getSku() {
        return sku;
    }

    public String getSerial() {
        return serial;
    }

    public String getProduto() {
        return produto;
    }

    public boolean isSynced() {
        return synced;
    }

    public void setSynced(boolean synced) {
        this.synced = synced;
    }

    // 🔥 NOVO: quantidade
    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    // 🔥 opcional (melhor prática)
    public void incrementarQuantidade() {
        this.quantidade++;
    }
}