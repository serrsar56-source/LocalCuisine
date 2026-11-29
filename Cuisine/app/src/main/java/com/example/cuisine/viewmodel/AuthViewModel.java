package com.example.cuisine.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.example.cuisine.data.repository.AuthRepository;

public class AuthViewModel extends AndroidViewModel {
    private final AuthRepository repo;
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> success = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application app) { super(app); repo = new AuthRepository(app); }

    public LiveData<Boolean> isLoading() { return loading; }
    public LiveData<Boolean> getSuccess() { return success; }
    public LiveData<String> getError() { return error; }
    public boolean isLoggedIn() { return repo.isLoggedIn(); }
    public void logout() { repo.logout(); }

    public void login(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) { error.setValue("Champs obligatoires"); return; }
        loading.setValue(true);
        repo.login(email, password, (ok, msg) -> {
            loading.setValue(false);
            if (ok) success.setValue(true); else error.setValue(msg);
        });
    }
}
