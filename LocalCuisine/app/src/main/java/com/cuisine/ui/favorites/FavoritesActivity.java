/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : FavoritesActivity.java
 * Description : Liste des plats favoris, retrait d'un favori, ouverture de la fiche
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.favorites;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.cuisine.R;
import com.cuisine.data.local.entity.Dish;
import com.cuisine.ui.detail.DishDetailActivity;
import com.cuisine.util.Constants;
import com.cuisine.util.FakeData;

import java.util.ArrayList;

public class FavoritesActivity extends AppCompatActivity implements FavoriteAdapter.Listener {

    private final ArrayList<Dish> favorites = new ArrayList<>();
    private FavoriteAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        tvEmpty = findViewById(R.id.tvEmpty);
        ListView list = findViewById(R.id.listFavorites);

        adapter = new FavoriteAdapter(this, favorites, this);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Intent i = new Intent(this, DishDetailActivity.class);
            i.putExtra(Constants.EXTRA_DISH_ID, favorites.get(position).id);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh(); // un favori a pu etre ajoute/retire depuis la fiche
    }

    private void refresh() {
        favorites.clear();
        for (int id : FakeData.FAVORITES) {
            Dish d = FakeData.findDish(id);
            if (d != null) favorites.add(d);
        }
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(favorites.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onRemove(Dish dish) {
        FakeData.setFavorite(dish.id, false);
        Toast.makeText(this, R.string.fav_removed, Toast.LENGTH_SHORT).show();
        refresh();
    }
}
