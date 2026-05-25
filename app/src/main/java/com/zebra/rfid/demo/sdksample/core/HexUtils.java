package com.zebra.rfid.demo.sdksample.core;


public class HexUtils {

    public static String stringToHex(String input) {                //Transformar Strings em Hexadecimais

        StringBuilder hex = new StringBuilder();

        byte[] bytes = input.getBytes();

        for (byte b : bytes) {
            hex.append(String.format("%02X", b));
        }

        return hex.toString();
    }

    public static String hexToString(String hex) {              //Faz o processo inverso, de Hexadecimal para String

        StringBuilder output = new StringBuilder();

        for (int i = 0; i < hex.length(); i += 2) {

            String str = hex.substring(i, i + 2);

            output.append(
                    (char) Integer.parseInt(str,16)
            );
        }

        return output.toString();
    }

}