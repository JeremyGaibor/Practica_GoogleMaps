package com.example.practica_googlemaps;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.GridView;
import android.widget.AdapterView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.practica_googlemaps.WebServices.Asynchtask;
import com.example.practica_googlemaps.WebServices.WebService;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MainActivityPaises extends AppCompatActivity implements Asynchtask {
    GridView lstNoticias;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_paises);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        lstNoticias = findViewById(R.id.lstNoticias);

        Map<String, String> datos = new HashMap<String, String>();
        WebService ws= new WebService("https://api.countrylayer.com/v2/all?access_key=ab69dfebb9a3e95f5f1958874766beaa",
                datos, MainActivityPaises.this, MainActivityPaises.this);
        ws.execute("GET");

    }

    @Override
    public void processFinish(String result) throws JSONException {

        JSONArray JSONlista = new JSONArray(result);
        ArrayList<Paises> listaPaises = Paises.JsonObjectsBuild(JSONlista);
        PaisesAdaptador adaptador = new PaisesAdaptador(this, listaPaises);
        lstNoticias.setAdapter(adaptador);

        lstNoticias.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {


                Paises pais = listaPaises.get(position);

                Intent i = new Intent(MainActivityPaises.this, DetallePaisActivity.class);
                i.putExtra("nombre", pais.getNombre());
                i.putExtra("bandera", pais.getPortada());
                i.putExtra("alpha2Code", pais.getAlpha2Code());

                startActivity(i);
            }
        });
    }
}