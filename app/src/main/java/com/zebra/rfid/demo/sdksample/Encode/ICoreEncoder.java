package com.zebra.rfid.demo.sdksample.Encode;

import com.zebra.rfid.demo.sdksample.core.HexUtils;
import android.util.Log;
import com.zebra.rfid.demo.sdksample.ProdutoDatabaseHelper;


//Sistema de Geração de EPC que será gravado na tag;
public class ICoreEncoder {

    public static String generateEpc(String sku, String serial) {

        String epcString = "IC" + sku + serial;

        Log.d(
                "EPC_DEBUG",
                "EPC_STRING=" + epcString
        );

        return HexUtils.stringToHex(epcString);
    }
}