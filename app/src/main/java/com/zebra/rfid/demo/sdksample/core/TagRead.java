package com.zebra.rfid.demo.sdksample.core;

public class TagRead {
//representação de uma tag lida pelo sistema;
    private String epc;

    private short rssi;

    public TagRead(String epc) {
        this.epc = epc;
    }

    public TagRead(String epc, short rssi) {
        this.epc = epc;
        this.rssi = rssi;
    }

    public String getEpc() {
        return epc;
    }

    public short getRssi() {
        return rssi;
    }
}