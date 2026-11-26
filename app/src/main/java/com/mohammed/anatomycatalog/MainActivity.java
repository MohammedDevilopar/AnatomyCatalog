package com.mohammed.anatomycatalog;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.anatomycatalog.DatabaseHelper;
import com.mohammed.anatomycatalog.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private SharedPreferences sharedPreferences;
    private DatabaseHelper databaseHelper;
    private static final String SHARED_PREF_NAME = "user_pref";
    private static final String KEY_REMEMBER = "is_remembered";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        databaseHelper = new DatabaseHelper(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        binding.tvForgotPasswordLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ForgotPasswordActivity.class);
                startActivity(intent);
            }
        });
        sharedPreferences = getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        boolean isRemembered = sharedPreferences.getBoolean(KEY_REMEMBER, false);
        if (isRemembered) {
            Intent intent = new Intent(MainActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        binding.btnLoginSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String username = binding.etLoginUsername.getText().toString().trim();
                String password = binding.etLoginPassword.getText().toString().trim();

                if (username.isEmpty()) {
                    binding.etLoginUsername.setError("الرجاء إدخال اسم المستخدم");
                    return;
                }

                if (password.isEmpty()) {
                    binding.etLoginPassword.setError("الرجاء إدخال كلمة المرور");
                    return;
                } else if (password.length() < 6) {
                    binding.etLoginPassword.setError("كلمة المرور يجب أن تكون 6 خانات أو أكثر");
                    return;
                }

                boolean isValidUser = databaseHelper.checkUserLogin(username, password);

                if (isValidUser) {
                    android.widget.Toast.makeText(MainActivity.this, "تم تسجيل الدخول بنجاح!", android.widget.Toast.LENGTH_SHORT).show();

                    boolean isChecked = binding.switchRememberMe.isChecked();
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean(KEY_REMEMBER, isChecked);
                    editor.apply();

                    Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    android.widget.Toast.makeText(MainActivity.this, "اسم المستخدم أو كلمة المرور غير صحيحة", android.widget.Toast.LENGTH_LONG).show();
                }
            }
        });

        binding.tvRegisterLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, MainActivity2.class);
                startActivity(intent);
            }
        });
    }
}