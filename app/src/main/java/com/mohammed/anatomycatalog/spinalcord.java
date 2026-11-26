package com.mohammed.anatomycatalog;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
// استيراد البياندينق الخاص بشاشة النخاع الشوكي
import com.example.anatomycatalog.DatabaseHelper;
import com.mohammed.anatomycatalog.databinding.ActivitySpinalcordBinding;

public class spinalcord extends AppCompatActivity {

    private ActivitySpinalcordBinding binding;
    private DatabaseHelper dbHelper;
    private final String organName = "Spinal Cord";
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
        EdgeToEdge.enable(this);


        binding = ActivitySpinalcordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        dbHelper = new DatabaseHelper(this);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        binding.btnBackToResult33.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        binding.CervicalRegion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.heartinformation.setText(
                        "Cervical Region:\n\n" +
                                "Located in the neck region, the nerves originating from it control the movement " +
                                "and sensation of the head, neck, shoulders, and arms, as well as the diaphragm " +
                                "muscle, which is essential for breathing."
                );
            }
        });

        binding.ThoracicRegion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.heartinformation.setText(
                        "Thoracic Region:\n\n" +
                                "Extends along the back and chest, and its nerves control the muscles of the trunk, " +
                                "chest, and parts of the abdomen, playing an important role in supporting body stability and balance."
                );
            }
        });

        binding.Lumbar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.heartinformation.setText(
                        "Lumbar & Sacral Region:\n\n" +
                                "Located in the lower back and at the end of the spinal cord, its nerves fully control " +
                                "the movement and sensation of the lower body, such as the pelvis, legs, and feet."
                );
            }
        });
        binding.btnYoutubeSpinal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String youtubeUrl = "https://www.youtube.com/results?search_query=spinal+cord+anatomy";

                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl));
                intent.setPackage("com.google.android.youtube");
                startActivity(intent);


            }
        });
        binding.btnSaveNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String noteText = binding.etMedicalNotes.getText().toString().trim();

                if (noteText.isEmpty()) {
                    Toast.makeText(spinalcord.this, "الرجاء كتابة ملاحظة أولاً!", Toast.LENGTH_SHORT).show();
                } else {
                    boolean isInserted = dbHelper.insertNote(organName, noteText, currentUsername);
                    if (isInserted) {
                        Toast.makeText(spinalcord.this, "تم حفظ ملاحظة الحبل الشوكي بنجاح", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(spinalcord.this, "فشل حفظ الملاحظة، حاول مجدداً!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
        binding.btnScanTextDD.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK);
                intent.setType("image/*");
                cameraLauncher.launch(intent);
            }
        });

        binding.btnViewNotesVV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.etMedicalNotes.setText("");

                Intent intent = new Intent(spinalcord.this, NotesListActivity.class);
                intent.putExtra("ORGAN_NAME", organName);
                startActivity(intent);
            }
        });
    }
    private void recognizeTextFromImageUri(com.google.mlkit.vision.common.InputImage image) {
        com.google.mlkit.vision.text.TextRecognizer recognizer =
                com.google.mlkit.vision.text.TextRecognition.getClient(
                        com.google.mlkit.vision.text.latin.TextRecognizerOptions.DEFAULT_OPTIONS
                );

        recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    String scannedText = visionText.getText();
                    if (!scannedText.isEmpty()) {
                        binding.etMedicalNotes.append("\n" + scannedText);
                        Toast.makeText(this, "تم استخراج النص بنجاح!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "لم يتم العثور على نص واضح في الصورة", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "فشل استخراج النص: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}