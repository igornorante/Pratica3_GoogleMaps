package com.example.maps_pratica3;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.maps.model.LatLng;
import java.time.Instant;

public class MainActivity extends AppCompatActivity {

    public LatLng VICOSA_DB;
    public LatLng ITABIRA_DB;
    public LatLng DPI_DB;

    public Instant timestamp;
    public BancoDados db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new BancoDados(this);

        Button btn_Itabira = findViewById(R.id.Itabira);
        Button btn_Vicosa = findViewById(R.id.Vicosa);
        Button btn_Departamento = findViewById(R.id.Departamento);
        Button btn_Fechar = findViewById(R.id.Fechar);
        Button btn_Relatorio = findViewById(R.id.Relatorio);

        btn_Itabira.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    timestamp = Instant.now();
                }
                Cursor c = db.buscar("Location", new String[]{"id","descricao", "latitude", "longitude"}, "descricao = 'ITABIRA'", "");
                int localID = LocalId(c);

                ContentValues valores = new ContentValues();
                valores.put("msg", "Procurou ITABIRA");
                valores.put("timestamp", timestamp.toString());
                valores.put("id_location", localID);

                db.Inserir("Logs", valores);
                ITABIRA_DB = RetornaLocalizacao(c);

                Intent intent = new Intent(MainActivity.this, MapsActivity.class);
                intent.putExtra("LatLng", ITABIRA_DB);
                startActivity(intent);
                finish();
            }
        });

        btn_Vicosa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    timestamp = Instant.now();
                }
                Cursor c = db.buscar("Location", new String[]{"id","descricao", "latitude", "longitude"}, "descricao = 'VICOSA'", "");
                int localID = LocalId(c);

                ContentValues valores = new ContentValues();
                valores.put("msg", "Procurou VICOSA");
                valores.put("timestamp", timestamp.toString());
                valores.put("id_location", localID);

                db.Inserir("Logs", valores);
                VICOSA_DB = RetornaLocalizacao(c);
                Toast.makeText(MainActivity.this, "VICOSA " + VICOSA_DB, Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(MainActivity.this, MapsActivity.class);
                intent.putExtra("LatLng", VICOSA_DB);
                startActivity(intent);
                finish();
            }
        });

        btn_Departamento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    timestamp = Instant.now();
                }
                Cursor c = db.buscar("Location", new String[]{"id","descricao", "latitude", "longitude"}, "descricao = 'DPI'", "");
                int localID = LocalId(c);

                ContentValues valores = new ContentValues();
                valores.put("msg", "Procurou DPI");
                valores.put("timestamp", timestamp.toString());
                valores.put("id_location", localID);

                db.Inserir("Logs", valores);

                DPI_DB = RetornaLocalizacao(c);

                Intent intent = new Intent(MainActivity.this, MapsActivity.class);
                intent.putExtra("LatLng", DPI_DB);
                startActivity(intent);
                finish();
            }
        });

        btn_Fechar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btn_Relatorio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, Report.class);
                startActivity(intent);
                finish();
            }
        });
    }

    public int LocalId(Cursor c) {
        int idLocal = -1;
        if (c.getCount() == 0) {
            Log.d("BANCO_DADOS", "Nenhum registro encontrado");
        } else {
            while (c.moveToNext()) {

                int id_location = c.getColumnIndex("id");
                int id_descricao = c.getColumnIndex("descricao");
                int id_latitude = c.getColumnIndex("latitude");
                int id_longitude = c.getColumnIndex("longitude");

                idLocal = c.getInt(id_location);
                String descricao = c.getString(id_descricao);
                double latitude = c.getDouble(id_latitude);
                double longitude = c.getDouble(id_longitude);

                Log.d("BANCO_DADOS - MAIN ACTIVITY",
                        "Registro encontrado -> " +
                                "id_location: " + idLocal +
                                "Descricao: " + descricao +
                                ", Latitude: " + latitude +
                                ", Longitude: " + longitude);
            }
        }
        return idLocal;
    }

    public LatLng RetornaLocalizacao(Cursor c) {

        if (c == null || c.getCount() == 0) {

            Log.d("BANCO_DADOS",
                    "Nenhum registro encontrado");

            return null;
        }

        if (c.moveToFirst()) {

            int id_latitude = c.getColumnIndex("latitude");
            int id_longitude = c.getColumnIndex("longitude");
            double latitude = c.getDouble(id_latitude);
            double longitude = c.getDouble(id_longitude);

            Log.d("BANCO_DADOS",
                    "Latitude: " + latitude +
                            " Longitude: " + longitude);

            return new LatLng(latitude, longitude);
        }

        return null;
    }

    @Override
    protected void onDestroy() {
        db.Fechar();
        super.onDestroy();

    }
}