package com.zebra.rfid.demo.sdksample.core;


import android.content.Context;


//Padronização de funções do sistema;
public interface IRfidService {

    void initialize(Context context);

    String connect();

    void disconnect();

    void destroy();

    void startInventory();

    void stopInventory();

    String writeICoreTag(String sku, String serial);

    void setCallback(RfidCallback callback);
    void scanBarcode();
}