package com.mohammed.anatomycatalog;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
// تأكد من عمل import لملف البياندينق الخاص بالشاشة
import com.mohammed.anatomycatalog.databinding.ActivityRespiratoryBinding;

public class RespiratoryActivity extends AppCompatActivity {

    private ActivityRespiratoryBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityRespiratoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        binding.btnHeartInteractive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RespiratoryActivity.this, heart.class);
                startActivity(intent);
            }
        });
    }
}