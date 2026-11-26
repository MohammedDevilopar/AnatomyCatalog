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

import com.example.anatomycatalog.DatabaseHelper;
import com.mohammed.anatomycatalog.databinding.ActivityBrainBinding;

public class Brain extends AppCompatActivity {

    private ActivityBrainBinding binding;
    private DatabaseHelper dbHelper;
    private final String organName = "Brain";
    private final String currentUsername = "user";


    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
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

        binding = ActivityBrainBinding.inflate(getLayoutInflater());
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

        binding.FrontalLobe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.heartinformation.setText("Frontal Lobe:\nResponsible for rational thinking, planning, and problem-solving.");
            }
        });

        binding.ParietalLobe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.heartinformation.setText("Parietal Lobe:\nResponsible for processing sensory information such as touch, pain, and temperature.");
            }
        });

        binding.TemporalLobe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.heartinformation.setText("Temporal Lobe:\nPrimarily responsible for processing sounds, understanding words, and memory.");
            }
        });

        binding.OccipitalLobe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                binding.heartinformation.setText("Occipital Lobe:\nResponsible for receiving signals from the eyes and translating them into images.");
            }
        });

        binding.btnYoutubeSpinalBB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String youtubeUrl = "https://www.youtube.com/results?search_query=brain+anatomy";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl));
                intent.setPackage("com.google.android.youtube");
                try {
                    startActivity(intent);
                } catch (Exception e) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl)));
                }
            }
        });

        binding.btnSaveNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String noteText = binding.etNoteText.getText().toString().trim();

                if (noteText.isEmpty()) {
                    Toast.makeText(Brain.this, "الرجاء كتابة ملاحظة أولاً!", Toast.LENGTH_SHORT).show();
                } else {
                    // إدخال النص إلى قاعدة البيانات
                    boolean isInserted = dbHelper.insertNote(organName, noteText, currentUsername);
                    if (isInserted) {
                        Toast.makeText(Brain.this, "تم حفظ ملاحظة المخ بنجاح", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(Brain.this, "فشل حفظ الملاحظة، حاول مجدداً!", Toast.LENGTH_SHORT).show();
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
                binding.etNoteText.setText("");

                Intent intent = new Intent(Brain.this, NotesListActivity.class);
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