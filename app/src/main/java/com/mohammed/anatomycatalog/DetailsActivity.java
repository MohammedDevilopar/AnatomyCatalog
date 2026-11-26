package com.mohammed.anatomycatalog;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.anatomycatalog.DatabaseHelper;
import com.mohammed.anatomycatalog.databinding.ActivityDetailsBinding;

public class DetailsActivity extends AppCompatActivity {

    ActivityDetailsBinding binding;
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

        binding = ActivityDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnScanTextDD.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK);
                intent.setType("image/*");
                cameraLauncher.launch(intent);
            }
        });


        binding.btnBackToResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        binding.pinPortalVein.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String text = "\n\nPortal Vein:\n" +
                        "It is a major blood vessel that carries nutrient-rich\n" +
                        "blood from the digestive tract, stomach, and spleen\n" +
                        "directly to the liver to be filtered and detoxified.";

                binding.information.setText(text);
            }
        });

        binding.pinGallbladder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String text = "\n\nGallbladder:\n" +
                        "A small pear-shaped organ located directly under the liver.\n" +
                        "Its primary function is to store and concentrate bile,\n" +
                        "a digestive fluid produced by the liver, and release it\n" +
                        "into the small intestine to help digest fats.";
                binding.information.setText(text);
            }
        });

        binding.pinRightLobe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String text = "\n\nRight Lobe:\n" +
                        "It is the largest part of the liver, occupying a vast area\n" +
                        "of the upper right quadrant of the abdomen. It processes\n" +
                        "large volumes of blood coming from the intestines.";

                binding.information.setText(text);
            }
        });

        binding.pinLeftLobe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String text = "\n\nLeft Lobe:\n" +
                        "It is the smaller and flatter part of the liver, located near\n" +
                        "the stomach area. Despite its smaller size, it contains\n" +
                        "a precise network of bile ducts and blood vessels.";

                binding.information.setText(text);
            }
        });
        binding.btnYoutubeLiver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String youtubeUrl = "https://www.youtube.com/results?search_query=liver+anatomy";

                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl));
                intent.setPackage("com.google.android.youtube");
                startActivity(intent);


            }
        });
        DatabaseHelper databaseHelper = new DatabaseHelper(this);
        String currentUsername = "user";
        String organName = "Liver";

        binding.btnSaveNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String noteText = binding.etNoteText.getText().toString().trim();
                if (noteText.isEmpty()) {
                    android.widget.Toast.makeText(DetailsActivity.this, "الرجاء كتابة ملاحظة أولاً!", android.widget.Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean isInserted = databaseHelper.insertNote(organName, noteText, currentUsername);
                if (isInserted) {
                    android.widget.Toast.makeText(DetailsActivity.this, "تم حفظ الملاحظة بنجاح!", android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    android.widget.Toast.makeText(DetailsActivity.this, "فشل حفظ الملاحظة", android.widget.Toast.LENGTH_SHORT).show();
                }
            }
        });

        binding.btnViewNotesVV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DetailsActivity.this, NotesListActivity.class);

                intent.putExtra("ORGAN_NAME", "Liver");
                startActivity(intent);
            }
        });

    }
    @Override
    protected void onResume() {
        super.onResume();
        if (binding != null && binding.etNoteText != null) {
            binding.etNoteText.setText("");
        }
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
}}