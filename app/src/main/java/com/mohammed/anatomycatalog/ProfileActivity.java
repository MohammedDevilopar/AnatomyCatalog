package com.mohammed.anatomycatalog;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    TextView tvName, tvEmail, tvFaculty, tvStudentLevel;
    Button btnEdit;
    ImageButton btnBackToHomeDD;
    ImageView imgProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvFaculty = findViewById(R.id.tvFaculty);
        tvStudentLevel = findViewById(R.id.tvStudentLevel);
        btnEdit = findViewById(R.id.btnEdit);
        imgProfile = findViewById(R.id.imgProfile);
        btnBackToHomeDD = findViewById(R.id.btn_back_to_home);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        if (tvFaculty != null) {
            tvFaculty.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String mapUrl = "https://maps.google.com/?q=UCAS+الكلية+الجامعية+للعلوم+التطبيقية";
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mapUrl));
                    startActivity(intent);
                }
            });
        }

        if (tvStudentLevel != null) {
            tvStudentLevel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String portalUrl = "https://my.ucas.edu.ps/login?backurl=/home";
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(portalUrl));
                    startActivity(intent);
                }
            });
        }

        if (btnBackToHomeDD != null) {
            btnBackToHomeDD.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        if (btnEdit != null) {
            btnEdit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(ProfileActivity.this, profilEdit.class);
                    startActivity(intent);
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileData();
    }

    private void loadProfileData() {
        SharedPreferences sharedPref = getSharedPreferences("UserProfile", Context.MODE_PRIVATE);
        String name = sharedPref.getString("name", "Mohammed");
        String email = sharedPref.getString("email", "malazzazy@smail.ucas.edu.ps");
        String faculty = sharedPref.getString("faculty", "Faculty of Medicine, UCAS");
        String studentLevel = sharedPref.getString("studentLevel", "Medical Student - Level 2");


        String savedImageString = sharedPref.getString("profileImage", null);

        if (tvName != null) tvName.setText(name);
        if (tvEmail != null) tvEmail.setText(email);
        if (tvFaculty != null) tvFaculty.setText(faculty);
        if (tvStudentLevel != null) tvStudentLevel.setText(studentLevel);

        if (imgProfile != null && savedImageString != null) {
            try {
                Bitmap bitmap = decodeImage(savedImageString);
                imgProfile.setImageBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private Bitmap decodeImage(String encodedImageString) {
        byte[] decodedString = Base64.decode(encodedImageString, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
    }
}