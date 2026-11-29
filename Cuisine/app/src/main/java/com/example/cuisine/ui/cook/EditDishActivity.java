package com.example.cuisine.ui.cook;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cuisine.util.Constants;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.bumptech.glide.Glide;
import java.io.File;
import java.io.IOException;
import com.example.cuisine.R;
import com.example.cuisine.data.remote.dto.DishDto;
import com.example.cuisine.databinding.ActivityEditDishBinding;
import com.example.cuisine.util.CameraHelper;
import com.example.cuisine.viewmodel.DishViewModel;

public class EditDishActivity extends AppCompatActivity {
    private ActivityEditDishBinding binding;
    private DishViewModel vm;
    private File photoFile;

    private final ActivityResultLauncher<Uri> takePicture =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && photoFile != null) {
                    Glide.with(this).load(photoFile).into(binding.ivPreview);
                } else {
                    photoFile = null;
                }
            });

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditDishBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        vm = new ViewModelProvider(this).get(DishViewModel.class);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnTakePhoto.setOnClickListener(v -> openCamera());
        binding.btnPublish.setOnClickListener(v -> publish());
    }

    private void openCamera() {
        try {
            photoFile = CameraHelper.createImageFile(this);
            takePicture.launch(CameraHelper.toUri(this, photoFile));
        } catch (IOException e) {
            Toast.makeText(this, R.string.edit_camera_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void publish() {
        String name = binding.etName.getText().toString().trim();
        String priceText = binding.etPrice.getText().toString().trim().replace(',', '.');
        if (name.isEmpty() || priceText.isEmpty()) {
            Toast.makeText(this, R.string.edit_required, Toast.LENGTH_SHORT).show();
            return;
        }
        DishDto dto = new DishDto();
        dto.name = name;
        dto.price = Double.parseDouble(priceText);
        dto.category = binding.etCategory.getText().toString().trim();
        dto.description = binding.etDescription.getText().toString().trim();
        // TODO : renseigner dto.latitude / dto.longitude avec LocationHelper

        binding.pbLoading.setVisibility(View.VISIBLE);
        vm.createDish(dto, photoFile, (ok, msg) -> {
            binding.pbLoading.setVisibility(View.GONE);
            if (ok) { Toast.makeText(this, R.string.edit_published, Toast.LENGTH_SHORT).show(); finish(); }
            else Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        });
    }
}
