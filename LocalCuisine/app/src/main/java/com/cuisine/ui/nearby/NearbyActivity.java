/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : NearbyActivity.java
 * Description : Plats a proximite : SeekBar du rayon (1 a 20 km), liste triee par distance.
 *               Position fictive (la geolocalisation reelle viendra au TP suivant).
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.nearby;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.cuisine.R;
import com.cuisine.data.local.entity.Dish;
import com.cuisine.ui.detail.DishDetailActivity;
import com.cuisine.util.Constants;
import com.cuisine.util.FakeData;

import java.util.ArrayList;
import java.util.Collections;

public class NearbyActivity extends AppCompatActivity {

    private final ArrayList<Dish> shown = new ArrayList<>();
    private NearbyDishAdapter adapter;
    private TextView tvRadius;
    private TextView tvCount;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nearby);

        TextView tvPosition = findViewById(R.id.tvPosition);
        tvRadius = findViewById(R.id.tvRadius);
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        SeekBar seek = findViewById(R.id.seekRadius);
        ListView list = findViewById(R.id.listNearby);

        tvPosition.setText(getString(R.string.nearby_position,
                Constants.DEFAULT_LAT, Constants.DEFAULT_LON));

        adapter = new NearbyDishAdapter(this, shown);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Intent i = new Intent(this, DishDetailActivity.class);
            i.putExtra(Constants.EXTRA_DISH_ID, shown.get(position).id);
            startActivity(i);
        });

        // SeekBar : progression 0..19  ->  rayon 1..20 km
        seek.setProgress(Constants.DEFAULT_RADIUS_KM - 1);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                refresh(progress + 1);
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) { }

            @Override
            public void onStopTrackingTouch(SeekBar bar) { }
        });

        refresh(Constants.DEFAULT_RADIUS_KM);
    }

    private void refresh(int radiusKm) {
        tvRadius.setText(getString(R.string.nearby_radius, radiusKm));

        shown.clear();
        for (Dish d : FakeData.DISHES) {
            if (d.distanceKm <= radiusKm) shown.add(d);
        }
        Collections.sort(shown, (a, b) -> Double.compare(a.distanceKm, b.distanceKm));

        adapter.notifyDataSetChanged();
        tvCount.setText(getString(R.string.nearby_count, shown.size()));
        tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
