package com.example.practica_googlemaps;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.practica_googlemaps.WebServices.Asynchtask;
import com.example.practica_googlemaps.WebServices.WebService;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.PolylineOptions;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class DetallePaisActivity extends AppCompatActivity
        implements OnMapReadyCallback, Asynchtask {

    GoogleMap mapa;
    TextView lblNombre, lblInfo;
    ImageView imgBandera;
    double north, south, east, west;

    boolean mapaListo = false;
    boolean datosListos = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle_pais);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Vistas PRIMERO
        lblNombre  = findViewById(R.id.lblNombre);
        lblInfo    = findViewById(R.id.lblInfo);
        imgBandera = findViewById(R.id.imageView2);

        String alpha2Code = getIntent().getStringExtra("alpha2Code");

        String link = "http://www.geognos.com/api/en/countries/info/" + alpha2Code + ".json";

        Map<String, String> datos = new HashMap<>();
        WebService ws = new WebService(
                link,
                datos,
                DetallePaisActivity.this,
                DetallePaisActivity.this
        );
        ws.execute("GET");

        lblNombre.setText(getIntent().getStringExtra("nombre"));
        Glide.with(this)
                .load(getIntent().getStringExtra("bandera"))
                .into(imgBandera);

        // MAPA
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.mapaquevedo);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mapa = googleMap;
        mapa.getUiSettings().setZoomControlsEnabled(true);
        mapaListo = true;
        intentarDibujar();
    }

    @Override
    public void processFinish(String result) throws JSONException {


        JSONObject root = new JSONObject(result);
        JSONObject results = root.getJSONObject("Results");

        // Nombre del país
        String nombrePais = results.getString("Name");

        // Capital
        JSONObject capitalObj = results.getJSONObject("Capital");
        String capital = capitalObj.getString("Name");

        // Centro del país
        JSONObject center = results;
        String geoCentro = center.getJSONArray("GeoPt").getDouble(0)
                + ", " + center.getJSONArray("GeoPt").getDouble(1);

        // Teléfono
        String telPref = results.getString("TelPref");

        // Códigos
        JSONObject codes = results.getJSONObject("CountryCodes");
        String iso2 = codes.getString("iso2");
        String iso3 = codes.getString("iso3");
        int isoN = codes.getInt("isoN");
        String fips = codes.getString("fips");

        // Rectángulo
        JSONObject geo = results.getJSONObject("GeoRectangle");
        north = geo.getDouble("North");
        south = geo.getDouble("South");
        east  = geo.getDouble("East");
        west  = geo.getDouble("West");

        lblInfo.setText(
                "País: " + nombrePais +
                        "\nCapital: " + capital +
                        "\nISO 2: " + iso2 +
                        "\nISO 3: " + iso3 +
                        "\nISO Num: " + isoN +
                        "\nFIPS: " + fips +
                        "\nTel Prefijo: +" + telPref +
                        "\nCentro: " + geoCentro
        );

        datosListos = true;
        intentarDibujar();
    }

    private void intentarDibujar() {
        if (!mapaListo || !datosListos) return;
        dibujarPais();
    }

    private void dibujarPais() {

        LatLng centro = new LatLng(
                (north + south) / 2,
                (east + west) / 2
        );

        CameraUpdate camUpd = CameraUpdateFactory.newLatLngZoom(centro, 3);

        mapa.moveCamera(camUpd);

        PolylineOptions lineas = new PolylineOptions()
                .add(new LatLng(north, west))
                .add(new LatLng(north, east))
                .add(new LatLng(south, east))
                .add(new LatLng(south, west))
                .add(new LatLng(north, west))
                .width(8)
                .color(Color.RED);

        mapa.addPolyline(lineas);
    }
}
