package com.example.maps_pratica3;

import android.app.ListActivity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class Report extends ListActivity {

    public BancoDados db;

    public ArrayList<String> lista_logs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new BancoDados(this);

        lista_logs = new ArrayList<>();

        Cursor c = db.buscar(
                "Logs",
                new String[]{"msg", "timestamp"},
                "",
                ""
        );

        while (c.moveToNext()) {

            String timestamp = c.getString(c.getColumnIndex("timestamp"));
            String msg = c.getString(c.getColumnIndex("msg"));



            lista_logs.add("Log " + (lista_logs.size()+1) + " - " + msg + "\nAcesso em: " + timestamp);
        }

        c.close();

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        lista_logs
                );

        setListAdapter(adapter);

        Button btn_voltar = findViewById(R.id.Voltar);
        btn_voltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Report.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

}