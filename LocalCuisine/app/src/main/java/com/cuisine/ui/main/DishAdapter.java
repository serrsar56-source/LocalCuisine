/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : DishAdapter.java
 * Description : ArrayAdapter personnalise du catalogue (ViewHolder + recyclage des vues)
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.main;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cuisine.R;
import com.cuisine.data.local.entity.Dish;

import java.util.List;

public class DishAdapter extends ArrayAdapter<Dish> {

    private static class ViewHolder {
        TextView name;
        TextView cook;
        TextView price;
        TextView distance;
    }

    public DishAdapter(@NonNull Context context, @NonNull List<Dish> dishes) {
        super(context, 0, dishes);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_dish, parent, false);
            h = new ViewHolder();
            h.name = convertView.findViewById(R.id.tvDishName);
            h.cook = convertView.findViewById(R.id.tvDishCook);
            h.price = convertView.findViewById(R.id.tvDishPrice);
            h.distance = convertView.findViewById(R.id.tvDishDistance);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        Dish d = getItem(position);
        if (d != null) {
            h.name.setText(d.name);
            h.cook.setText(getContext().getString(R.string.cook_category, d.cook, d.category));
            h.price.setText(getContext().getString(R.string.price_format, d.price));
            h.distance.setText(getContext().getString(R.string.distance_format, d.distanceKm));
        }
        return convertView;
    }
}
