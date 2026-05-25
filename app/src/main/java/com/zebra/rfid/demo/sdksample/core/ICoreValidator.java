package com.zebra.rfid.demo.sdksample.core;

public class ICoreValidator {

    public static boolean isValidSku(String sku) {         //Valida se o SKU apresenta 10 digitos.
        if (sku == null || sku.length() != 10) return false;
        for (char c : sku.toCharArray()) {
            if (!Character.isDigit(c)) return false;
        }
        return true;
    }


    public static boolean isValidSerial(String serial) {          //Verifica se o número de Série e alfanumérico;
        if (serial == null || serial.isEmpty()) {
            return true;
        }
        for (char c : serial.toCharArray()) {
            if (!Character.isLetterOrDigit(c)) return false;
        }
        return true;
    }


    public static boolean isValidTagFormat(String decodedTag) {        //Confirma se a etiqueta começa com o prefixo "IC".
        if (decodedTag == null || decodedTag.length() < 12) return false;
        if (!decodedTag.startsWith("IC")) return false;

        String skuPart = decodedTag.substring(2, 12);
        return isValidSku(skuPart);
    }
}