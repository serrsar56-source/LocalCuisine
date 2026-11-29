package com.example.cuisine.data.repository;

import android.os.Handler;
import android.os.Looper;
import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Response;
import com.example.cuisine.data.local.AppDatabase;
import com.example.cuisine.data.local.dao.DishDao;
import com.example.cuisine.data.local.entity.Dish;
import com.example.cuisine.data.remote.*;
import com.example.cuisine.data.remote.dto.*;
import com.example.cuisine.util.*;

public class DishRepository {
    private final DishDao dao;
    private final ApiService api = RetrofitClient.getApi();
    private final ExecutorService io = Executors.newFixedThreadPool(4);
    private final Handler main = new Handler(Looper.getMainLooper());

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<List<Dish>> nearby = new MutableLiveData<>();

    public DishRepository(Context context) { dao = AppDatabase.get(context).dishDao(); }

    public LiveData<List<Dish>> getCatalog() { return dao.getAll(); }          // cache Room, mis à jour automatiquement
    public LiveData<Dish> getDish(long id) { return dao.getById(id); }
    public LiveData<Boolean> isLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<List<Dish>> getNearby() { return nearby; }

    /** Chargement asynchrone : le cache s'affiche tout de suite, puis l'API rafraîchit la base. */
    public void refresh() {
        loading.postValue(true);
        io.execute(() -> {
            try {
                Response<PageResponse<DishDto>> r = api.getDishes(0, Constants.PAGE_SIZE, null).execute();
                if (r.isSuccessful() && r.body() != null) {
                    dao.insertAll(Mapper.toEntities(r.body().items));
                    error.postValue(null);
                } else {
                    error.postValue("Erreur serveur : " + r.code());
                    seedIfEmpty();
                }
            } catch (IOException e) {
                error.postValue("Connexion indisponible");
                seedIfEmpty();
            } finally {
                loading.postValue(false);
            }
        });
    }

    /** Données de démonstration : utilisées seulement si l'API est injoignable ET que le cache est vide. */
    private void seedIfEmpty() {
        if (!dao.getAllSync().isEmpty()) return;
        List<Dish> demo = new ArrayList<>();
        demo.add(demo(1, "Couscous au poulet", "Amina", 14.5, "PLAT", 4.7f, "Semoule roulée à la main, poulet fermier et légumes de saison.", 0.008, 0.005));
        demo.add(demo(2, "Brik à l'œuf", "Sami", 4.0, "ENTREE", 4.5f, "Feuille croustillante, œuf coulant, thon et persil.", 0.012, -0.006));
        demo.add(demo(3, "Gratin de légumes", "Karim", 9.0, "PLAT", 4.4f, "Légumes du marché, béchamel maison.", -0.015, 0.010));
        demo.add(demo(4, "Gâteau à la cerise", "Lina", 6.5, "DESSERT", 4.8f, "Gâteau moelleux, cerises et crème.", 0.020, 0.015));
        demo.add(demo(5, "Salade fraîcheur", "Karim", 7.0, "ENTREE", 4.3f, "Salade de saison, tomates, olives.", -0.030, -0.020));
        demo.add(demo(6, "Tajine d'agneau", "Amina", 16.0, "PLAT", 4.9f, "Agneau mijoté, pruneaux et amandes.", 0.060, 0.050));
        dao.insertAll(demo);
    }

    private Dish demo(long id, String name, String cook, double price, String category, float rating,
                      String description, double dLat, double dLng) {
        final double baseLat = 37.4220, baseLng = -122.0840;   // position par défaut de l'émulateur
        Dish d = new Dish();
        d.id = id; d.cookId = id; d.cookName = cook; d.name = name; d.price = price;
        d.category = category; d.rating = rating; d.description = description;
        d.latitude = baseLat + dLat; d.longitude = baseLng + dLng;
        d.distanceKm = DistanceUtils.distanceKm(baseLat, baseLng, d.latitude, d.longitude);
        d.updatedAt = System.currentTimeMillis();
        return d;
    }

    public void loadNearby(double lat, double lng, int radiusKm) {
        loading.postValue(true);
        io.execute(() -> {
            try {
                Response<PageResponse<DishDto>> r = api.getNearby(lat, lng, radiusKm).execute();
                if (r.isSuccessful() && r.body() != null) {
                    List<Dish> list = Mapper.toEntities(r.body().items);
                    dao.insertAll(list);
                    nearby.postValue(list);
                } else {
                    error.postValue("Erreur serveur : " + r.code());
                }
            } catch (IOException e) {
                // Hors ligne : on calcule la distance localement à partir du cache
                List<Dish> cached = dao.getAllSync();
                List<Dish> result = new ArrayList<>();
                for (Dish d : cached) {
                    d.distanceKm = DistanceUtils.distanceKm(lat, lng, d.latitude, d.longitude);
                    if (d.distanceKm <= radiusKm) result.add(d);
                }
                Collections.sort(result, (a, b) -> Double.compare(a.distanceKm, b.distanceKm));
                nearby.postValue(result);
            } finally {
                loading.postValue(false);
            }
        });
    }

    /** Crée un plat puis envoie sa photo (compressée) si elle existe. */
    public void createDish(DishDto dto, File photo, RepoCallback callback) {
        io.execute(() -> {
            try {
                Response<DishDto> r = api.createDish(dto).execute();
                if (!r.isSuccessful() || r.body() == null) {
                    main.post(() -> callback.onResult(false, "Erreur serveur : " + r.code()));
                    return;
                }
                if (photo != null) {
                    File small = CameraHelper.compress(photo);
                    RequestBody body = RequestBody.create(small, MediaType.parse("image/jpeg"));
                    MultipartBody.Part part = MultipartBody.Part.createFormData("photo", small.getName(), body);
                    api.uploadPhoto(r.body().id, part).execute();
                }
                main.post(() -> callback.onResult(true, null));
            } catch (IOException e) {
                main.post(() -> callback.onResult(false, "Connexion indisponible"));
            }
        });
    }
}
