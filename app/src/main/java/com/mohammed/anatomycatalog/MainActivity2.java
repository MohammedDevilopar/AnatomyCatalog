
package com.mohammed.anatomycatalog;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

import com.example.anatomycatalog.DatabaseHelper;
import com.mohammed.anatomycatalog.databinding.ActivityMain2Binding;

public class MainActivity2 extends AppCompatActivity {


      ActivityMain2Binding binding;
    DatabaseHelper databaseHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMain2Binding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        databaseHelper = new DatabaseHelper(this);
        binding.btnRegisterSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String name = binding.etRegisterName.getText().toString().trim();
                String email = binding.etRegisterEmail.getText().toString().trim();
                String username = binding.etRegisterUsername.getText().toString().trim();
                String password = binding.etRegisterPassword.getText().toString().trim();

                if (name.isEmpty()) {
                    binding.etRegisterName.setError("الرجاء إدخال الاسم الكامل");
                    return;
                }
                if (username.isEmpty()) {
                    binding.etRegisterUsername.setError("الرجاء إدخال اسم المستخدم");
                    return;
                }
                if (email.isEmpty()) {
                    binding.etRegisterEmail.setError("الرجاء إدخال البريد الإلكتروني");

                } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    binding.etRegisterEmail.setError("صيغة البريد الإلكتروني غير صحيحة!");
                    return;
                }
                if (password.isEmpty()) {
                    binding.etRegisterPassword.setError("الرجاء إدخال كلمة المرور");
                    return;
                } else if (password.length() < 6) {
                    binding.etRegisterPassword.setError("كلمة المرور يجب أن تكون 6 خانات أو أكثر");
                    return;
                }

                boolean isInserted = databaseHelper.insertUser(username, email, password);

                if (isInserted) {
                    android.widget.Toast.makeText(MainActivity2.this, "تم إنشاء الحساب بنجاح!", android.widget.Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(MainActivity2.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    android.widget.Toast.makeText(MainActivity2.this, "فشل إنشاء الحساب! قد يكون الحساب موجود مسبقاً", android.widget.Toast.LENGTH_SHORT).show();
                }

            }
        });
        binding.tvLoginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity2.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}