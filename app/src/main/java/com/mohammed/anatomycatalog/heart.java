package com.mohammed.anatomycatalog;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.anatomycatalog.DatabaseHelper;
import com.google.mlkit.vision.common.InputImage;
import com.mohammed.anatomycatalog.databinding.ActivityHeartBinding;

public class heart extends AppCompatActivity {

    private ActivityHeartBinding binding;
    private DatabaseHelper dbHelper;
    private final String organName = "Heart";
    private final String currentUsername = "user";

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    android.net.Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        try {

                            com.google.mlkit.vision.common.InputImage image =
                                    com.google.mlkit.vision.common.InputImage.fromFilePath(this, imageUri);

                            recognizeTextFromImageUri(image);
                        } catch (Exception e) {
                            Toast.makeText(this, "فشل تحميل الصورة", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
    );


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHeartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnScanText.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            cameraLauncher.launch(intent);
        });
        dbHelper = new DatabaseHelper(this);
        binding.btnBackToResultHH.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }


        binding.pinLeftLobe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.btnInformation.setText("Aorta:\n\n" +
                        "It is the largest and most important artery in the human body. It originates from the left ventricle of the heart and distributes oxygen-rich blood and nutrients to all organs and tissues of the body through its multiple branches.");

            }
        });

        binding.pinPortalVein.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.btnInformation.setText("Left Ventricle:\n\n" +
                        "It is one of the four chambers of the heart, characterized by its very thick muscular walls " +
                        "compared to the other chambers. Its primary function is to receive oxygenated blood " +
                        "coming from the left atrium and pump it with great force into the aorta, and from there " +
                        "to all cells of the body.");
            }
        });

        binding.LeftVentricle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.btnInformation.setText("It is the largest and thickest of the four chambers of the heart in terms of its muscular wall. " +
                        "It receives oxygen-rich (oxygenated) blood from the left atrium through the bicuspid valve, " +
                        "and handles the primary and most powerful task in the circulatory system, which is pumping " +
                        "this blood with immense force into the aorta and from there to all parts and organs of the human body.");
            }

        });
        binding.btnYoutubeHeart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String youtubeUrl = "https://www.youtube.com/results?search_query=heart+anatomy";

                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl));
                intent.setPackage("com.google.android.youtube");
                startActivity(intent);


            }
        });

        binding.btnSaveNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String noteText = binding.etNoteText.getText().toString().trim();
                if (noteText.isEmpty()) {
                    Toast.makeText(heart.this, "الرجاء كتابة ملاحظة أولاً!", Toast.LENGTH_SHORT).show();
                } else {

                    boolean isInserted = dbHelper.insertNote(organName, noteText, currentUsername);
                    if (isInserted) {
                        Toast.makeText(heart.this, "تم حفظ ملاحظة القلب  بنجاح", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(heart.this, "فشل حفظ الملاحظة، حاول مجدداً!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        binding.btnViewNotesVV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(heart.this, NotesListActivity.class);
                intent.putExtra("ORGAN_NAME", organName);
                startActivity(intent);
                binding.etNoteText.setText("");
            }
        });

    }

        private void recognizeTextFromImageUri (com.google.mlkit.vision.common.InputImage image) {
            com.google.mlkit.vision.text.TextRecognizer recognizer =
                    com.google.mlkit.vision.text.TextRecognition.getClient(com.google.mlkit.vision.text.latin.TextRecognizerOptions.DEFAULT_OPTIONS);

            recognizer.process(image)
                    .addOnSuccessListener(visionText -> {
                        String scannedText = visionText.getText();
                        if (!scannedText.isEmpty()) {
                            binding.etNoteText.append("\n" + scannedText);
                            Toast.makeText(this, "تم استخراج الملاحظة بنجاح!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "لم يتم العثور على نص واضح في الصورة", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "فشل استخراج النص: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });

        }
    }