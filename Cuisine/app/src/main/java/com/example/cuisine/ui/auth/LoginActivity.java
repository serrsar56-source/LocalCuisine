package com.example.cuisine.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cuisine.util.Constants;
import com.example.cuisine.databinding.ActivityLoginBinding;
import com.example.cuisine.ui.main.MainActivity;
import com.example.cuisine.util.SessionManager;
import com.example.cuisine.viewmodel.AuthViewModel;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private AuthViewModel vm;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        vm = new ViewModelProvider(this).get(AuthViewModel.class);

        if (vm.isLoggedIn()) { openMain(); return; }

        // Mode démo : accès sans serveur (compte cuisinier fictif)
        binding.btnDemo.setOnClickListener(v -> {
            new SessionManager(this).save("demo-token", 0, "COOK");
            openMain();
        });

        binding.btnLogin.setOnClickListener(v ->
                vm.login(binding.etEmail.getText().toString().trim(),
                         binding.etPassword.getText().toString()));

        vm.isLoading().observe(this, l -> binding.pbLoading.setVisibility(l ? View.VISIBLE : View.GONE));
        vm.getError().observe(this, e -> {
            binding.tvError.setText(e);
            binding.tvError.setVisibility(e == null ? View.GONE : View.VISIBLE);
        });
        vm.getSuccess().observe(this, ok -> { if (Boolean.TRUE.equals(ok)) openMain(); });
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
