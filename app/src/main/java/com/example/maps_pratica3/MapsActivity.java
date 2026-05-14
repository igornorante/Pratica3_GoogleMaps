package com.example.maps_pratica3;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback, LocationListener {
    public LatLng VICOSA_DB;
    public LatLng ITABIRA_DB;
    public LatLng DPI_DB;
    public LatLng USUARIO;
    private LatLng localSelecionado;
    public BancoDados db;
    private GoogleMap mapa;
    public LocationManager lm;
    public Criteria criteria;
    public  String provider;
    public int tempo = 5000;
    public int distancia = 0;
    private Marker marcadorUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();

        db = new BancoDados(this);

        Cursor c = db.buscar("Location", new String[]{"descricao", "latitude", "longitude"}, "", "");

        if (c.getCount() == 0) {
            Log.d("BANCO_DADOS", "Nenhum registro encontrado");
        } else {

            while (c.moveToNext()) {

                int id_descricao = c.getColumnIndex("descricao");
                int id_latitude = c.getColumnIndex("latitude");
                int id_longitude = c.getColumnIndex("longitude");

                String descricao = c.getString(id_descricao);
                double latitude = c.getDouble(id_latitude);
                double longitude = c.getDouble(id_longitude);

                Log.d("BANCO_DADOS",
                        "Registro encontrado -> " +
                                "Descricao: " + descricao +
                                ", Latitude: " + latitude +
                                ", Longitude: " + longitude);

                switch (descricao) {
                    case "VICOSA":
                        VICOSA_DB = new LatLng(latitude, longitude);
                        break;

                    case "ITABIRA":
                        ITABIRA_DB = new LatLng(latitude, longitude);
                        break;

                    case "DPI":
                        DPI_DB = new LatLng(latitude, longitude);
                        break;
                }
            }
        }

        localSelecionado = intent.getParcelableExtra("LatLng");

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        criteria = new Criteria();

        PackageManager packageManager = getPackageManager();
        boolean temGPS = packageManager.hasSystemFeature(packageManager.FEATURE_LOCATION_GPS);

        if(temGPS){
            criteria.setAccuracy(Criteria.ACCURACY_FINE);
        }
        else{
            criteria.setAccuracy(Criteria.ACCURACY_COARSE);
        }

        Button btn_voltar = findViewById(R.id.Voltar_maps);
        btn_voltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent it = new Intent(MapsActivity.this, MainActivity.class);
                startActivity(it);
                finish();
            }
        });



    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {

        mapa = googleMap;

        if(VICOSA_DB != null) {
            Toast.makeText(this, "VICOSA BANCO", Toast.LENGTH_SHORT).show();
            mapa.addMarker(new MarkerOptions().position(VICOSA_DB).title("Minha casa em Viçosa"));
        }
        if(ITABIRA_DB != null) {
            mapa.addMarker(new MarkerOptions().position(ITABIRA_DB).title("Minha casa em Itabira"));
        }
        if(DPI_DB != null) {
            mapa.addMarker(new MarkerOptions().position(DPI_DB).title("Departamento DPI/UFV"));
        }
        mapa.setMapType(GoogleMap.MAP_TYPE_SATELLITE);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mapa.setMyLocationEnabled(true);
        }

        if (localSelecionado != null) {
            CameraUpdate updt =
                    CameraUpdateFactory.newLatLngZoom(localSelecionado, 18);

            mapa.animateCamera(updt);
        }
    }

    public void mostrar_vicosa(View v){
        CameraUpdate updt = CameraUpdateFactory.newLatLngZoom(VICOSA_DB, 18);
        mapa.animateCamera(updt);
    }
    public void mostrar_itabira(View v){
        CameraUpdate updt = CameraUpdateFactory.newLatLngZoom(ITABIRA_DB, 18);
        mapa.animateCamera(updt);
    }
    public void mostrar_dpi(View v){
        CameraUpdate updt = CameraUpdateFactory.newLatLngZoom(DPI_DB, 18);
        mapa.animateCamera(updt);
    }

    public void mostrar_usuario(View v){
        CameraUpdate updt = CameraUpdateFactory.newLatLngZoom(USUARIO, 18);
        mapa.animateCamera(updt);
    }


    @Override
    public void onLocationChanged(@NonNull Location location) {
        if(location != null){
            final Location aleatorio = new Location(provider);
            aleatorio.setLatitude(-20.754498897385678);
            aleatorio.setLongitude(-42.88036236405097);

            double latitude = location.getLatitude();
            double longitude = location.getLongitude();
            //double velocidade = location.getSpeed();
            //double distancia = location.distanceTo(aleatorio);

            //Toast.makeText(this, "Localização do usuario" + latitude + " " + longitude, Toast.LENGTH_SHORT).show();
            USUARIO = new LatLng(latitude, longitude);

            if (marcadorUsuario != null) {
                marcadorUsuario.remove();
            }

            marcadorUsuario = mapa.addMarker(new MarkerOptions().position(USUARIO).title("Minha Localização Atual").icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
        }
    }

    @Override
    protected void onStart() {
        super.onStart();

        provider = lm.getBestProvider(criteria, true);

        if (provider == null) {
            Log.e("TESTE", "Sem provedor");
        }
        else {

            if (ActivityCompat.checkSelfPermission(this,
                    Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED
                    &&
                    ActivityCompat.checkSelfPermission(this,
                            Manifest.permission.ACCESS_COARSE_LOCATION)
                            != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                        },
                        1
                );

                return;
            }

            Log.i("TESTE", "Provedor encontrado");

            lm.requestLocationUpdates(provider, tempo, distancia, this);
        }
    }

    @Override
    protected void onDestroy() {
        lm.removeUpdates(this);
        db.Fechar();
        super.onDestroy();
    }
}