package com.example.practica_googlemaps;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import com.bumptech.glide.Glide;
public class PaisesAdaptador extends ArrayAdapter<Paises> {
    public PaisesAdaptador(Context context, ArrayList<Paises> datos) {
        super(context, R.layout.lyitem, datos);
    }
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View item = inflater.inflate(R.layout.lyitem, null);

        TextView lblPais = (TextView)item.findViewById(R.id.lblPais);
        lblPais.setText(getItem(position).getNombre());

        ImageView imageView = (ImageView)item.findViewById(R.id.imgBandera);
        Glide.with(this.getContext()).load(getItem(position).getPortada()).into(imageView);

        return(item);

    }
}
