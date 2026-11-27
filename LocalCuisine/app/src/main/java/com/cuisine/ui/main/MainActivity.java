/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : MainActivity.java
 * Description : Catalogue : recherche, filtre par categorie (Spinner), Options Menu,
 *               PopupMenu Profil, AlertDialog de deconnexion
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.cuisine.R;
import com.cuisine.data.local.entity.Dish;
import com.cuisine.ui.auth.LoginActivity;
import com.cuisine.ui.cart.CartActivity;
import com.cuisine.ui.cook.EditDishActivity;
import com.cuisine.ui.detail.DishDetailActivity;
import com.cuisine.ui.favorites.FavoritesActivity;
import com.cuisine.ui.nearby.NearbyActivity;
import com.cuisine.ui.orders.OrdersActivity;
import com.cuisine.util.Constants;
import com.cuisine.util.FakeData;
import com.cuisine.util.SessionManager;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private final ArrayList<Dish> shown = new ArrayList<>();
    private DishAdapter adapter;
    private EditText etSearch;
    private Spinner spCategory;
    private TextView tvEmpty;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        session = new SessionManager(this);
        String user = getIntent().getStringExtra(Constants.EXTRA_USER_NAME);
        if (user != null) setTitle(getString(R.string.main_title) + " – " + user);

        etSearch = findViewById(R.id.etSearch);
        spCategory = findViewById(R.id.spCategory);
        tvEmpty = findViewById(R.id.tvEmpty);
        ListView list = findViewById(R.id.listDishes);
        Button btnProfile = findViewById(R.id.btnProfile);

        // Spinner : "Toutes les categories" + categories
        ArrayList<String> cats = new ArrayList<>();
        cats.add(getString(R.string.all_categories));
        for (String c : FakeData.CATEGORIES) cats.add(c);
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, cats);
        spCategory.setAdapter(catAdapter);

        adapter = new DishAdapter(this, shown);
        list.setAdapter(adapter);

        list.setOnItemClickListener((parent, view, position, id) -> {
            Dish d = shown.get(position);
            Intent i = new Intent(this, DishDetailActivity.class);
            i.putExtra(Constants.EXTRA_DISH_ID, d.id);
            startActivity(i);
        });

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        btnProfile.setOnClickListener(this::showProfileMenu);
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyFilters(); // un plat publie peut etre apparu
    }

    private void applyFilters() {
        String query = etSearch.getText().toString().trim().toLowerCase();
        int pos = spCategory.getSelectedItemPosition();
        String category = pos > 0 ? FakeData.CATEGORIES[pos - 1] : null;

        shown.clear();
        for (Dish d : FakeData.DISHES) {
            boolean okCat = category == null || d.category.equals(category);
            boolean okText = query.isEmpty()
                    || d.name.toLowerCase().contains(query)
                    || d.cook.toLowerCase().contains(query);
            if (okCat && okText) shown.add(d);
        }
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /* ---------- Options Menu (barre d'action) ---------- */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_bottom_nav, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_nearby) {
            startActivity(new Intent(this, NearbyActivity.class));
            return true;
        } else if (id == R.id.action_favorites) {
            startActivity(new Intent(this, FavoritesActivity.class));
            return true;
        } else if (id == R.id.action_cart) {
            startActivity(new Intent(this, CartActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.about_title)
                    .setMessage(R.string.about_msg)
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* ---------- PopupMenu du bouton Profil ---------- */
    private void showProfileMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_profile, popup.getMenu());
        // Seul un cuisinier peut publier un plat
        popup.getMenu().findItem(R.id.action_new_dish).setVisible(session.isCook());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_orders) {
                startActivity(new Intent(this, OrdersActivity.class));
            } else if (id == R.id.action_new_dish) {
                startActivity(new Intent(this, EditDishActivity.class));
            } else if (id == R.id.action_logout) {
                confirmLogout();
            }
            return true;
        });
        popup.show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dlg_logout_title)
                .setMessage(R.string.dlg_logout_msg)
                .setPositiveButton(R.string.yes, (d, w) -> {
                    session.logout();
                    Intent i = new Intent(this, LoginActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
