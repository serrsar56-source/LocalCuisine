/*
 * Projet      : Cuisine – Catalogue de plats faits maison & Commandes
 * Fichier     : LoginActivity.java
 * Description : Ecran de connexion : validation locale, choix du role, ouverture du catalogue
 * Responsable(s) :
 *  - Abdechchafik Mohamed
 *  - El Haddadi Hiba
 *  - Serrar Sara
 */
package com.cuisine.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.cuisine.R;
import com.cuisine.ui.main.MainActivity;
import com.cuisine.util.Constants;
import com.cuisine.util.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private RadioButton rbCook;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        session = new SessionManager(this);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rbCook = findViewById(R.id.rbCook);
        Button btnLogin = findViewById(R.id.btnLogin);

        // Session deja ouverte : on saute l'ecran de connexion
        if (session.isLoggedIn()) {
            openMain(session.getEmail());
            return;
        }

        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.err_email));
            etEmail.requestFocus();
            return;
        }
        if (password.length() < 5) {
            etPassword.setError(getString(R.string.err_password));
            etPassword.requestFocus();
            return;
        }

        session.login(email, rbCook.isChecked());
        Toast.makeText(this, getString(R.string.welcome, email), Toast.LENGTH_SHORT).show();
        openMain(email);
    }

    private void openMain(String email) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(Constants.EXTRA_USER_NAME, email);
        startActivity(intent);
        finish();
    }
}
