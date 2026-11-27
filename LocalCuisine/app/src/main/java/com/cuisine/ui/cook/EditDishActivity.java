/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : EditDishActivity.java
 * Description : Publication d'un plat par le cuisinier (formulaire valide, ajout au catalogue).
 *               La prise de photo (CameraHelper) sera branchee au TP suivant.
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.cook;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.cuisine.R;
import com.cuisine.util.FakeData;
import com.cuisine.util.SessionManager;

public class EditDishActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etPrice;
    private EditText etDescription;
    private Spinner spCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_dish);

        etName = findViewById(R.id.etName);
        etPrice = findViewById(R.id.etPrice);
        etDescription = findViewById(R.id.etDescription);
        spCategory = findViewById(R.id.spCategory);
        Button btnPhoto = findViewById(R.id.btnPhoto);
        Button btnPublish = findViewById(R.id.btnPublish);

        spCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, FakeData.CATEGORIES));

        btnPhoto.setOnClickListener(v ->
                Toast.makeText(this, R.string.photo_later, Toast.LENGTH_SHORT).show());

        btnPublish.setOnClickListener(v -> publish());
    }

    private void publish() {
        String name = etName.getText().toString().trim();
        String priceText = etPrice.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError(getString(R.string.err_required));
            etName.requestFocus();
            return;
        }
        double price;
        try {
            price = Double.parseDouble(priceText);
            if (price <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            etPrice.setError(getString(R.string.err_price));
            etPrice.requestFocus();
            return;
        }

        String cook = new SessionManager(this).getEmail();
        FakeData.addDish(name, cook, (String) spCategory.getSelectedItem(), price,
                0.5, 0f, desc, "—");

        Toast.makeText(this, getString(R.string.dish_published, name), Toast.LENGTH_SHORT).show();
        finish();
    }
}
