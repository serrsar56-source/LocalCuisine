/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : CheckoutActivity.java
 * Description : Validation de la commande : retrait/livraison, adresse, creneau (Spinner),
 *               DatePickerDialog, TimePickerDialog, confirmation (AlertDialog)
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.checkout;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.cuisine.R;
import com.cuisine.data.local.entity.Order;
import com.cuisine.util.Constants;
import com.cuisine.util.FakeData;

import java.util.Calendar;
import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {

    private static final String[] SLOTS = {"Matin (9h–12h)", "Midi (12h–15h)", "Soir (18h–21h)"};

    private RadioGroup rgMode;
    private EditText etAddress;
    private Spinner spSlot;
    private TextView tvDateTime;

    private String dateText = null;
    private String timeText = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        double total = getIntent().getDoubleExtra(Constants.EXTRA_TOTAL, FakeData.cartTotal());
        ((TextView) findViewById(R.id.tvTotal)).setText(getString(R.string.cart_total, total));

        rgMode = findViewById(R.id.rgMode);
        etAddress = findViewById(R.id.etAddress);
        spSlot = findViewById(R.id.spSlot);
        tvDateTime = findViewById(R.id.tvDateTime);
        Button btnDate = findViewById(R.id.btnDate);
        Button btnTime = findViewById(R.id.btnTime);
        Button btnConfirm = findViewById(R.id.btnConfirm);

        spSlot.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, SLOTS));

        // L'adresse n'est utile que pour la livraison
        rgMode.setOnCheckedChangeListener((group, checkedId) ->
                etAddress.setVisibility(checkedId == R.id.rbDelivery ? View.VISIBLE : View.GONE));

        btnDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (picker, y, m, d) -> {
                dateText = String.format(Locale.FRANCE, "%02d/%02d/%04d", d, m + 1, y);
                updateDateTime();
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnTime.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this, (picker, h, min) -> {
                timeText = String.format(Locale.FRANCE, "%02d:%02d", h, min);
                updateDateTime();
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        });

        btnConfirm.setOnClickListener(v -> confirm());
    }

    private void updateDateTime() {
        String d = dateText != null ? dateText : "--/--/----";
        String t = timeText != null ? timeText : "--:--";
        tvDateTime.setText(d + "  " + t);
    }

    private void confirm() {
        boolean delivery = rgMode.getCheckedRadioButtonId() == R.id.rbDelivery;
        String address = etAddress.getText().toString().trim();

        if (delivery && address.isEmpty()) {
            etAddress.setError(getString(R.string.err_address));
            etAddress.requestFocus();
            return;
        }
        if (dateText == null || timeText == null) {
            Toast.makeText(this, R.string.err_date, Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_order_title)
                .setMessage(getString(R.string.confirm_order_msg, FakeData.cartTotal()))
                .setPositiveButton(R.string.yes, (d, w) -> placeOrder(delivery, address))
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void placeOrder(boolean delivery, String address) {
        String mode = getString(delivery ? R.string.mode_delivery : R.string.mode_pickup);
        String slot = dateText + " " + timeText + " – " + spSlot.getSelectedItem();
        Order o = FakeData.createOrder(mode, delivery ? address : "", slot);

        Intent result = new Intent();
        result.putExtra(Constants.EXTRA_ORDER_ID, o.id);
        setResult(Activity.RESULT_OK, result);
        finish();
    }
}
