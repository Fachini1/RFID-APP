package com.zebra.rfid.demo.sdksample;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ProdutoDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "inventario.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_PRODUTOS = "produtos";

    public ProdutoDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE controle_serial (" +
                        "id INTEGER PRIMARY KEY," +
                        "ultimo_serial INTEGER)"
        );

        db.execSQL(
                "INSERT INTO controle_serial(id, ultimo_serial) VALUES(1,0)"
        );

        db.execSQL(
                "CREATE TABLE produtos (" +
                        "sku TEXT PRIMARY KEY," +
                        "nome TEXT)"
        );
    }
    public synchronized String gerarProximoSerial() {

        SQLiteDatabase db = getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT ultimo_serial FROM controle_serial WHERE id=1",
                null
        );

        int ultimo = 0;

        if(cursor.moveToFirst()){
            ultimo = cursor.getInt(0);
        }

        cursor.close();

        int proximo = ultimo + 1;

        ContentValues values = new ContentValues();
        values.put("ultimo_serial", proximo);

        db.update(
                "controle_serial",
                values,
                "id=1",
                null
        );

        return String.valueOf(proximo);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS produtos");
        db.execSQL("DROP TABLE IF EXISTS controle_serial");

        onCreate(db);
    }

    public void salvarProduto(String sku, String nome) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("sku", sku);
        values.put("nome", nome);

        db.insertWithOnConflict(
                TABLE_PRODUTOS,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
        );
    }

    public String buscarProduto(String sku) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT nome FROM produtos WHERE sku=?",
                new String[]{sku}
        );

        if(cursor.moveToFirst()) {

            String nome =
                    cursor.getString(0);

            cursor.close();
            return nome;
        }

        cursor.close();

        return null;
    }
}