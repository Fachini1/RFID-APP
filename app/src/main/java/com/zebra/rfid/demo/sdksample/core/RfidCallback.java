package com.zebra.rfid.demo.sdksample.core;


import java.util.List;
//Mecanismo de callback para processamento de eventos do leitor;
public interface RfidCallback {

    void onTagRead(TagRead tag);

    void onTriggerChanged(boolean pressed);

    void onBarcodeRead(String barcode);

    void onStatusChanged(String status);

    void onError(String error);

    void onTagsRead(List<TagRead> tags);
}