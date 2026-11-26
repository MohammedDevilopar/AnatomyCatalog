package com.mohammed.anatomycatalog;

import static android.opengl.ETC1.encodeImage;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.mohammed.anatomycatalog.databinding.ActivityProfilEditBinding;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;


public class profilEdit extends AppCompatActivity {
    ActivityProfilEditBinding binding;


    private String encodedImageString = null;


    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            try {
                                binding.imgProfile.setImageURI(imageUri);

                                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                                encodedImageString = encodeImage(bitmap);

                            } catch (Exception e) {
                                e.printStackTrace();
                                Toast.makeText(profilEdit.this, "فشل في تحميل الصورة", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                }
            }
    );


    private String encodeImage(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 50, baos);
        byte[] b = baos.toByteArray();
        return Base64.encodeToString(b, Base64.DEFAULT);
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityProfilEditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        SharedPreferences sharedPref = getSharedPreferences("UserProfile", Context.MODE_PRIVATE);
        String savedImageString = sharedPref.getString("profileImage", null);


        if (savedImageString != null) {
            Bitmap bitmap = decodeImage(savedImageString);

            binding.imgProfile.setImageBitmap(bitmap);
        }

        binding.btnEditPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                galleryLauncher.launch(intent);
            }
        });

        binding.btnBackToProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }


        loadCurrentData();

        binding.btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfileData();
            }
        });
    }

    private void loadCurrentData() {
        SharedPreferences sharedPref = getSharedPreferences("UserProfile", Context.MODE_PRIVATE);
        String name = sharedPref.getString("name", "Mohammed");
        String email = sharedPref.getString("email", "malazzazy@smail.ucas.edu.ps");
        String faculty = sharedPref.getString("faculty", "Faculty of Medicine, UCAS");
        String studentLevel = sharedPref.getString("studentLevel", "Medical Student - Level 2");

        // تعبئة الحقول بالبيانات المخزنة لتعديلها
        binding.etName.setText(name);
        binding.etEmail.setText(email);
        binding.etFaculty.setText(faculty);
        binding.etStudentLevel.setText(studentLevel);
    }

    private void saveProfileData() {
        SharedPreferences sharedPref = getSharedPreferences("UserProfile", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();


        editor.putString("name", binding.etName.getText().toString().trim());
        editor.putString("email", binding.etEmail.getText().toString().trim());
        editor.putString("faculty", binding.etFaculty.getText().toString().trim());
        editor.putString("studentLevel", binding.etStudentLevel.getText().toString().trim());
        editor.putString("profileImage", encodedImageString);
        editor.apply(); // حفظ التعديلات

        finish();
    }

    private Bitmap decodeImage(String encodedImageString) {
        byte[] decodedString = Base64.decode(encodedImageString, Base64.DEFAULT);
        return BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
    }
}