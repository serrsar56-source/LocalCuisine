/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : OrdersActivity.java
 * Description : Historique des commandes : filtre par statut (Spinner), detail au clic
 *               (AlertDialog), changement de statut au clic long (simulation cuisinier)
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.orders;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.cuisine.R;
import com.cuisine.data.local.entity.CartItem;
import com.cuisine.data.local.entity.Order;
import com.cuisine.util.FakeData;

import java.util.ArrayList;

public class OrdersActivity extends AppCompatActivity {

    private final ArrayList<Order> shown = new ArrayList<>();
    private OrderAdapter adapter;
    private Spinner spStatus;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        spStatus = findViewById(R.id.spStatus);
        tvEmpty = findViewById(R.id.tvEmpty);
        ListView list = findViewById(R.id.listOrders);

        ArrayList<String> filters = new ArrayList<>();
        filters.add(getString(R.string.filter_all));
        for (String s : FakeData.STATUSES) filters.add(s);
        spStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, filters));

        adapter = new OrderAdapter(this, shown);
        list.setAdapter(adapter);

        spStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refresh();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        list.setOnItemClickListener((parent, view, position, id) -> showDetail(shown.get(position)));
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            changeStatus(shown.get(position));
            return true;
        });
    }

    private void refresh() {
        int pos = spStatus.getSelectedItemPosition();
        String status = pos > 0 ? FakeData.STATUSES[pos - 1] : null;

        shown.clear();
        for (Order o : FakeData.ORDERS) {
            if (status == null || o.status.equals(status)) shown.add(o);
        }
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showDetail(Order o) {
        StringBuilder sb = new StringBuilder();
        for (CartItem ci : o.items) {
            sb.append(ci.quantity).append(" × ").append(ci.dish.name)
                    .append("  (").append(getString(R.string.price_format, ci.lineTotal()))
                    .append(")\n");
        }
        sb.append("\n").append(getString(R.string.cart_total, o.total));
        sb.append("\n").append(o.mode);
        if (!o.address.isEmpty()) sb.append(" – ").append(o.address);
        sb.append("\n").append(o.slot);
        sb.append("\n").append(getString(R.string.order_status, o.status));

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.order_line, o.id))
                .setMessage(sb.toString())
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    private void changeStatus(Order o) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.order_line, o.id))
                .setItems(FakeData.STATUSES, (dialog, which) -> {
                    o.status = FakeData.STATUSES[which];
                    Toast.makeText(this, getString(R.string.order_status_changed, o.status),
                            Toast.LENGTH_SHORT).show();
                    refresh();
                })
                .show();
    }
}
