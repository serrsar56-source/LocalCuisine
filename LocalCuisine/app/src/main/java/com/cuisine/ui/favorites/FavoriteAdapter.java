/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : FavoriteAdapter.java
 * Description : ArrayAdapter des favoris avec bouton Retirer
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.favorites;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cuisine.R;
import com.cuisine.data.local.entity.Dish;

import java.util.List;

public class FavoriteAdapter extends ArrayAdapter<Dish> {

    public interface Listener {
        void onRemove(Dish dish);
    }

    private static class ViewHolder {
        TextView name;
        TextView cook;
        Button remove;
    }

    private final Listener listener;

    public FavoriteAdapter(@NonNull Context context, @NonNull List<Dish> dishes,
                           @NonNull Listener listener) {
        super(context, 0, dishes);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_favorite, parent, false);
            h = new ViewHolder();
            h.name = convertView.findViewById(R.id.tvFavName);
            h.cook = convertView.findViewById(R.id.tvFavCook);
            h.remove = convertView.findViewById(R.id.btnFavRemove);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        final Dish d = getItem(position);
        if (d != null) {
            h.name.setText(d.name);
            h.cook.setText(d.cook);
            h.remove.setOnClickListener(v -> listener.onRemove(d));
        }
        return convertView;
    }
}
