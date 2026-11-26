package com.mohammed.anatomycatalog;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import com.mohammed.anatomycatalog.databinding.ActivityHomeBinding;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
// 1. التبديل الذكي: عند الضغط على شريط البحث (يظهر الخيارات إذا كانت مخفية، ويخفيها إذا كانت ظاهرة)
        binding.searchViewDevices.setOnQueryTextFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean hasFocus) {
                if (hasFocus) {
                    // أول ما يضغط وتتفتح لأول مرة
                    binding.layoutCategories.setVisibility(View.VISIBLE);
                }
            }
        });

// ولضمان التبديل التناوبي عند الضغط على جسم صندوق البحث نفسه:
        binding.searchViewDevices.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (binding.layoutCategories.getVisibility() == View.VISIBLE) {
                    binding.layoutCategories.setVisibility(View.GONE);
                } else {
                    binding.layoutCategories.setVisibility(View.VISIBLE);
                }
            }
        });



// 3. برمجة أزرار الانتقال للأجهزة الطبية الثلاثة عند الضغط عليها
        binding.cardDigestive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(HomeActivity.this, DigestiveListActivity.class);
                startActivity(intent);
            }
        });

        // 1. زر الجهاز التنفسي
        binding.cardRespiratory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, RespiratoryActivity.class);
                startActivity(intent);
            }
        });

        // 2. زر الجهاز العصبي (الذي قمنا بتعديل الـ ID الخاص به إلى btnNervousSystem)
        binding.btnNervousSystem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, nervousSystem.class);
                startActivity(intent);
            }
        });

    } // هادي قفلة دالة onCreate الصح اللي بالسطر 68
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_menu, menu);
        return true;
    }

    // 2. دالة مسؤولة عن تنفيذ الأوامر لما تضغط على أي خيار بالمنيو
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // لو ضغط على الملف الشخصي
        if (id == R.id.menu_profile) {
            // كود الانتقال السحري للشاشة الجديدة
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            startActivity(intent);
            return true;
        }
        // لو ضغط على الإعدادات
        else if (id == R.id.menu_settings) {
            Toast.makeText(this, "الإعدادات ستتوفر قريباً", Toast.LENGTH_SHORT).show();
            return true;
        }
        // لو ضغط على تسجيل الخروج

else if (id == R.id.menu_logout) {

                new AlertDialog.Builder(HomeActivity.this)
                        .setTitle("Logout")
                        .setMessage("Are you sure you want to logout?")
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                                SharedPreferences sharedPreferences = getSharedPreferences("user_pref", MODE_PRIVATE);
                                sharedPreferences.edit().putBoolean("is_remembered", false).apply();

                                Toast.makeText(HomeActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();

                                Intent intent = new Intent(HomeActivity.this, MainActivity.class);
                                startActivity(intent);
                                finish();
                            }
                        })
                        .setNegativeButton("No", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss(); // إغلاق الرسالة فقط والبقاء في التطبيق
                            }
                        })
                        .setCancelable(true)
                        .show();

                return true;
            }




        return super.onOptionsItemSelected(item);
    }
}