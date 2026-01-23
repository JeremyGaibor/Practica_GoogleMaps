package com.example.practica_googlemaps;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class Paises {
    private String portada;
    private String nombre;
    private String alpha2Code;

    public Paises(JSONObject a) throws JSONException {
        nombre = a.getString("name").toString();
        alpha2Code = a.getString("alpha2Code");
        portada = "http://www.geognos.com/api/en/countries/flag/"+ a.getString("alpha2Code") + ".png";
    }

    public static ArrayList<Paises> JsonObjectsBuild(JSONArray datos) throws JSONException {
        ArrayList<Paises> paises = new ArrayList<>();
        for (int i = 0; i < datos.length() && i<20; i++) {
            paises.add(new Paises(datos.getJSONObject(i)));
        }
        return paises;
    }

    public String getNombre() {
        return nombre;
    }
    public String getPortada() {
        return portada;
    }
    public String getAlpha2Code() {
        return alpha2Code;
    }
}
