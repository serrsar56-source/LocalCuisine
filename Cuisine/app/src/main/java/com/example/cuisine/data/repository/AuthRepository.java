package com.example.cuisine.data.repository;

import android.content.Context;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.example.cuisine.data.remote.*;
import com.example.cuisine.data.remote.dto.*;
import com.example.cuisine.util.SessionManager;

public class AuthRepository {
    private final ApiService api = RetrofitClient.getApi();
    private final SessionManager session;

    public AuthRepository(Context context) { session = new SessionManager(context); }

    public boolean isLoggedIn() { return session.isLoggedIn(); }
    public void logout() { session.logout(); }

    public void login(String email, String password, RepoCallback callback) {
        api.login(new LoginRequest(email, password)).enqueue(new Callback<LoginResponse>() {
            @Override public void onResponse(Call<LoginResponse> call, Response<LoginResponse> r) {
                if (r.isSuccessful() && r.body() != null) {
                    session.save(r.body().token, r.body().userId, r.body().role);
                    callback.onResult(true, null);
                } else {
                    callback.onResult(false, "Identifiants incorrects (" + r.code() + ")");
                }
            }
            @Override public void onFailure(Call<LoginResponse> call, Throwable t) {
                callback.onResult(false, "Connexion impossible");
            }
        });
    }
}
