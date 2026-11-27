/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : CartAdapter.java
 * Description : ArrayAdapter du panier : boutons - / + / supprimer geres via un Listener
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.cart;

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
import com.cuisine.data.local.entity.CartItem;

import java.util.List;

public class CartAdapter extends ArrayAdapter<CartItem> {

    public interface Listener {
        void onQuantityChanged(CartItem item, int delta);

        void onDelete(CartItem item);
    }

    private static class ViewHolder {
        TextView name;
        TextView detail;
        TextView qty;
        Button minus;
        Button plus;
        Button delete;
    }

    private final Listener listener;

    public CartAdapter(@NonNull Context context, @NonNull List<CartItem> items,
                       @NonNull Listener listener) {
        super(context, 0, items);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_cart_line, parent, false);
            h = new ViewHolder();
            h.name = convertView.findViewById(R.id.tvLineName);
            h.detail = convertView.findViewById(R.id.tvLineDetail);
            h.qty = convertView.findViewById(R.id.tvLineQty);
            h.minus = convertView.findViewById(R.id.btnLineMinus);
            h.plus = convertView.findViewById(R.id.btnLinePlus);
            h.delete = convertView.findViewById(R.id.btnLineDelete);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        final CartItem item = getItem(position);
        if (item != null) {
            h.name.setText(item.dish.name);
            h.detail.setText(getContext().getString(R.string.cart_line_detail,
                    item.dish.price, item.quantity));
            h.qty.setText(String.valueOf(item.quantity));
            h.minus.setOnClickListener(v -> listener.onQuantityChanged(item, -1));
            h.plus.setOnClickListener(v -> listener.onQuantityChanged(item, +1));
            h.delete.setOnClickListener(v -> listener.onDelete(item));
        }
        return convertView;
    }
}
