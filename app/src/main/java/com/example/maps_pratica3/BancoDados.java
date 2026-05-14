package com.example.maps_pratica3;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.google.android.gms.maps.model.LatLng;

public class BancoDados {
    protected SQLiteDatabase db;

    private final String NOME_BANCO = "Pratica3";

    private final String[] SCRIPT_DATABASE_CREATE = new String[] {
            "CREATE TABLE Location (id INTEGER PRIMARY KEY AUTOINCREMENT,"+
                    " descricao TEXT NOT NULL, latitude REAL, longitude REAL);",
            "CREATE TABLE Logs (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "msg TEXT NOT NULL, " +
                    "timestamp TEXT, id_location INTEGER," +
                    " FOREIGN KEY(id_location) REFERENCES Location(id));" ,
            "INSERT INTO Location (descricao, latitude, longitude) VALUES ('VICOSA', -20.754498897384465, -42.88036236403697);",
            "INSERT INTO Location (descricao, latitude, longitude) VALUES ('ITABIRA', -19.630966356269198, -43.21474959111298);",
            "INSERT INTO Location (descricao, latitude, longitude) VALUES ('DPI', -20.76489732544357, -42.86833205854056);"};





    public BancoDados(Context ctx){
        //Cria ou abre conexão com o banco de dados
        db = ctx.openOrCreateDatabase(NOME_BANCO, Context.MODE_PRIVATE, null);

        Cursor c = buscar("sqlite_master", null, "type = 'table'", "");

        if(c.getCount() == 1){
            for (String s : SCRIPT_DATABASE_CREATE) {
                db.execSQL(s);
            }
        }

        c.close();
    }

    public Cursor buscar(String tabela, String colunas[], String where, String orderBy) {
        Cursor c;
        if(!where.equals("")){
            c = db.query(tabela, colunas, where, null, null, null, orderBy);
        }
        else{
            c = db.query(tabela, colunas, null, null, null, null, orderBy);
        }
        return c;
    }

    public long Inserir(String tabela, ContentValues valores){
        long id = db.insert(tabela, null, valores);
        return id;
    }

    public long Atualizar(String tabela, ContentValues valores, String where){
        int qnt = db.update(tabela, valores, where, null);
        return qnt;
    }

    public long Deletar(String tabela, ContentValues valores, String where){
        int qnt = db.delete(tabela, where, null);
        return qnt;
    }

    public void Abrir(Context ctx){
        db = ctx.openOrCreateDatabase(NOME_BANCO, Context.MODE_PRIVATE, null);
    }

    public void Fechar(){
        if(db != null){
            db.close();
        }
    }

    public void resetarBanco(Context ctx){

        Fechar();

        ctx.deleteDatabase(NOME_BANCO);

        db = ctx.openOrCreateDatabase(
                NOME_BANCO,
                Context.MODE_PRIVATE,
                null
        );

        for (String s : SCRIPT_DATABASE_CREATE) {
            db.execSQL(s);
        }
    }
}