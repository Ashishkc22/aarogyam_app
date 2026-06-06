package com.aarogyam7r.test.activities;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.aarogyam7r.test.databinding.ActivityAddHospital2Binding;

public class AddHospital2 extends AppCompatActivity {

    private ActivityAddHospital2Binding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddHospital2Binding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.photosAddBtn.setOnClickListener(v -> {

        });
    }

}
