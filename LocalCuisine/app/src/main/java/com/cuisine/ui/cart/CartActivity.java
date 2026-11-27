/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : CartActivity.java
 * Description : Panier : modification des quantites, total, vidage (AlertDialog),
 *               passage a la validation (resultat renvoye par CheckoutActivity)
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.cart;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.cuisine.R;
import com.cuisine.data.local.entity.CartItem;
import com.cuisine.ui.checkout.CheckoutActivity;
import com.cuisine.util.Constants;
import com.cuisine.util.FakeData;

public class CartActivity extends AppCompatActivity implements CartAdapter.Listener {

    private CartAdapter adapter;
    private TextView tvTotal;
    private TextView tvEmpty;

    // Resultat de la validation : on affiche le numero de commande puis on rafraichit
    private final ActivityResultLauncher<Intent> checkoutLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    int orderId = result.getData().getIntExtra(Constants.EXTRA_ORDER_ID, -1);
                    Toast.makeText(this, getString(R.string.order_created, orderId),
                            Toast.LENGTH_LONG).show();
                }
                refresh();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        tvTotal = findViewById(R.id.tvTotal);
        tvEmpty = findViewById(R.id.tvEmpty);
        ListView list = findViewById(R.id.listCart);
        Button btnClear = findViewById(R.id.btnClear);
        Button btnOrder = findViewById(R.id.btnOrder);
        TextView tvLast = findViewById(R.id.tvLastAdded);

        String msg = getIntent().getStringExtra(Constants.EXTRA_MESSAGE);
        if (msg != null) {
            tvLast.setText(msg);
            tvLast.setVisibility(View.VISIBLE);
        }

        adapter = new CartAdapter(this, FakeData.CART, this);
        list.setAdapter(adapter);

        btnClear.setOnClickListener(v -> {
            if (FakeData.CART.isEmpty()) return;
            new AlertDialog.Builder(this)
                    .setTitle(R.string.btn_clear)
                    .setMessage(R.string.cart_clear_msg)
                    .setPositiveButton(R.string.yes, (d, w) -> {
                        FakeData.CART.clear();
                        refresh();
                    })
                    .setNegativeButton(R.string.no, null)
                    .show();
        });

        btnOrder.setOnClickListener(v -> {
            if (FakeData.CART.isEmpty()) {
                Toast.makeText(this, R.string.cart_empty, Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(this, CheckoutActivity.class);
            i.putExtra(Constants.EXTRA_TOTAL, FakeData.cartTotal());
            checkoutLauncher.launch(i);
        });

        refresh();
    }

    private void refresh() {
        adapter.notifyDataSetChanged();
        tvTotal.setText(getString(R.string.cart_total, FakeData.cartTotal()));
        tvEmpty.setVisibility(FakeData.CART.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onQuantityChanged(CartItem item, int delta) {
        int q = item.quantity + delta;
        if (q < 1) {
            FakeData.CART.remove(item);
        } else {
            item.quantity = q;
        }
        refresh();
    }

    @Override
    public void onDelete(CartItem item) {
        FakeData.CART.remove(item);
        refresh();
    }
}
