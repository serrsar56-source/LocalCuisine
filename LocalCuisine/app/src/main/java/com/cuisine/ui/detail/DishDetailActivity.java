/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : DishDetailActivity.java
 * Description : Fiche d'un plat : quantite, favoris (CheckBox), ajout au panier, Toast
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.detail;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.cuisine.R;
import com.cuisine.data.local.entity.Dish;
import com.cuisine.ui.cart.CartActivity;
import com.cuisine.util.Constants;
import com.cuisine.util.FakeData;

public class DishDetailActivity extends AppCompatActivity {

    private Dish dish;
    private int qty = 1;
    private int lastAddedQty = 0;
    private TextView tvQty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dish_detail);

        int id = getIntent().getIntExtra(Constants.EXTRA_DISH_ID, -1);
        dish = FakeData.findDish(id);
        if (dish == null) {
            Toast.makeText(this, R.string.dish_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvDetailName)).setText(dish.name);
        ((TextView) findViewById(R.id.tvDetailCook)).setText(dish.cook);
        ((TextView) findViewById(R.id.tvDetailCategory)).setText(dish.category);
        ((TextView) findViewById(R.id.tvDetailPrice))
                .setText(getString(R.string.price_format, dish.price));
        ((TextView) findViewById(R.id.tvDetailAllergens)).setText(dish.allergens);
        ((TextView) findViewById(R.id.tvDetailDescription)).setText(dish.description);
        ((RatingBar) findViewById(R.id.ratingDetail)).setRating(dish.rating);

        tvQty = findViewById(R.id.tvQty);
        tvQty.setText(String.valueOf(qty));

        Button btnMinus = findViewById(R.id.btnMinus);
        Button btnPlus = findViewById(R.id.btnPlus);
        Button btnAdd = findViewById(R.id.btnAddCart);
        Button btnView = findViewById(R.id.btnViewCart);
        CheckBox chk = findViewById(R.id.chkFavorite);

        chk.setChecked(FakeData.isFavorite(dish.id));
        chk.setOnCheckedChangeListener((button, checked) -> {
            FakeData.setFavorite(dish.id, checked);
            Toast.makeText(this, checked ? R.string.fav_added : R.string.fav_removed,
                    Toast.LENGTH_SHORT).show();
        });

        btnMinus.setOnClickListener(v -> {
            if (qty > 1) {
                qty--;
                tvQty.setText(String.valueOf(qty));
            }
        });
        btnPlus.setOnClickListener(v -> {
            qty++;
            tvQty.setText(String.valueOf(qty));
        });

        btnAdd.setOnClickListener(v -> {
            FakeData.addToCart(dish, qty);
            lastAddedQty = qty;
            Toast.makeText(this, getString(R.string.added_cart, qty, dish.name),
                    Toast.LENGTH_SHORT).show();
        });

        btnView.setOnClickListener(v -> {
            Intent i = new Intent(this, CartActivity.class);
            if (lastAddedQty > 0) {
                i.putExtra(Constants.EXTRA_MESSAGE,
                        getString(R.string.cart_last_added, dish.name, lastAddedQty));
            }
            startActivity(i);
        });
    }
}
