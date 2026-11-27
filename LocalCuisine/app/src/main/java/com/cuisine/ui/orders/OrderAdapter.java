/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : OrderAdapter.java
 * Description : ArrayAdapter de l'historique des commandes
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.orders;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cuisine.R;
import com.cuisine.data.local.entity.Order;

import java.util.List;

public class OrderAdapter extends ArrayAdapter<Order> {

    private static class ViewHolder {
        TextView title;
        TextView info;
        TextView status;
    }

    public OrderAdapter(@NonNull Context context, @NonNull List<Order> orders) {
        super(context, 0, orders);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_order, parent, false);
            h = new ViewHolder();
            h.title = convertView.findViewById(R.id.tvOrderTitle);
            h.info = convertView.findViewById(R.id.tvOrderInfo);
            h.status = convertView.findViewById(R.id.tvOrderStatus);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        Order o = getItem(position);
        if (o != null) {
            h.title.setText(getContext().getString(R.string.order_line, o.id));
            h.info.setText(getContext().getString(R.string.order_info, o.total, o.mode));
            h.status.setText(o.status);
        }
        return convertView;
    }
}
