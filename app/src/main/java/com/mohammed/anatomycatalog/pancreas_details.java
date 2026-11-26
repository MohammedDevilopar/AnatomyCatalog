package com.mohammed.anatomycatalog;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.anatomycatalog.DatabaseHelper;
import com.mohammed.anatomycatalog.databinding.ActivityPancreasDetailsBinding;import android.content.Intent;
import android.graphics.Bitmap;
import android.provider.MediaStore;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.annotation.Nullable;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

public class pancreas_details extends AppCompatActivity {

    private ActivityPancreasDetailsBinding binding;
    private static final int CAMERA_REQUEST_CODE = 101;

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
        binding = ActivityPancreasDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());



        binding.btnScanText.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            cameraLauncher.launch(intent);
        });
        DatabaseHelper databaseHelper;

        databaseHelper = new DatabaseHelper(this);

        binding.btnSaveNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String noteText = binding.etNoteText.getText().toString().trim();

                if (noteText.isEmpty()) {
                    Toast.makeText(pancreas_details.this, "الرجاء كتابة ملاحظة أولاً قبل الحفظ!", Toast.LENGTH_SHORT).show();
                    return;
                }

                String organName = "pancreas";

                String currentUsername = "user";

                boolean isInserted = databaseHelper.insertNote(organName, noteText, currentUsername);

                if (isInserted) {
                    Toast.makeText(pancreas_details.this, "تم حفظ الملاحظة بنجاح في قاعدة البيانات!", Toast.LENGTH_SHORT).show();
                    binding.etNoteText.setText("");
                } else {
                    Toast.makeText(pancreas_details.this, "فشل حفظ الملاحظة، حاول مجدداً", Toast.LENGTH_SHORT).show();
                }
            }
        });
        binding.btnViewNotes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(pancreas_details.this, NotesListActivity.class);
                intent.putExtra("ORGAN_NAME", "pancreas");
                startActivity(intent);
            }
        });

        binding.btnBackToResult2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        binding.pinRightLobe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.pancreasInformation.setText("Tail of Pancreas:\n\n" +
                        "It is the narrow, terminal left end of the pancreas. Anatomically, " +
                        "the tail region is highly characterized by being very rich in clusters " +
                        "of 'Islets of Langerhans' cells. These cells are responsible for " +
                        "producing and secreting insulin hormone directly into the bloodstream " +
                        "to regulate blood sugar levels.");
            }
        });

        binding.pinLeftLobe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.pancreasInformation.setText("Gallbladder & Bile Duct:\n\n" +
                        "This green part represents the gallbladder connected to the common bile duct. " +
                        "This duct passes behind the head of the pancreas to join the pancreatic duct " +
                        "and open into the duodenum, and its function is to transport bile to " +
                        "assist in fat digestion.");
            }
        });

        binding.pinPortalVein.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.pancreasInformation.setText("Superior Mesenteric Vein:\n\n" +
                        "This is the blue vessel, a major vein that passes directly behind the neck " +
                        "of the pancreas. It collects nutrient-rich blood from the small intestine " +
                        "and unites with the splenic vein behind the pancreas to form the hepatic portal vein.");
            }
        });

        binding.pinGallbladder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                binding.pancreasInformation.setText("Pancreatic Body & Duct:\n\n" +
                        "It represents the body of the pancreas extending transversely, inside of which " +
                        "runs the main pancreatic duct (the small white tube). This duct collects " +
                        "digestive juices and enzymes (such as amylase and lipase) and transports " +
                        "them directly to the digestive system.");
            }
        });
        binding.btnYoutubeSpinalBB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String youtubeUrl = "https://www.youtube.com/results?search_query=pancreas+anatomy";

                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl));
                intent.setPackage("com.google.android.youtube");
                startActivity(intent);


            }
        });

    }

    public static class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

        private Context context;
        private Cursor cursor;
        private DatabaseHelper dbHelper;

        public NotesAdapter(Context context, Cursor cursor) {
            this.context = context;
            this.cursor = cursor;
            this.dbHelper = new DatabaseHelper(context);
        }

        @NonNull
        @Override
        public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.activity_item_note, parent, false);
            return new NoteViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
            if (!cursor.moveToPosition(position)) return;

            final int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String noteText = cursor.getString(cursor.getColumnIndexOrThrow("note_text"));

            holder.tvNoteText.setText(noteText);

            holder.btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(context)
                        .setTitle("حذف الملاحظة")
                        .setMessage("هل أنت متأكد من حذف هذه الملاحظة؟")
                        .setPositiveButton("نعم", (dialog, msgId) -> {
                            if (dbHelper.deleteNote(id)) {
                                Toast.makeText(context, "تم الحذف بنجاح", Toast.LENGTH_SHORT).show();
                                ((NotesListActivity) context).refreshNotesList();
                            }
                        })
                        .setNegativeButton("إلغاء", null)
                        .show();
            });

            holder.btnEdit.setOnClickListener(v -> {
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("تعديل الملاحظة");
                final EditText input = new EditText(context);
                input.setText(holder.tvNoteText.getText().toString());
                builder.setView(input);

                builder.setPositiveButton("تعديل", (dialog, which) -> {
                    String newText = input.getText().toString().trim();
                    if (!newText.isEmpty()) {
                        if (dbHelper.updateNote(id, newText)) {
                            Toast.makeText(context, "تم التعديل بنجاح", Toast.LENGTH_SHORT).show();
                            ((NotesListActivity) context).refreshNotesList();
                        }
                    }
                }).setNegativeButton("إلغاء", null);
                builder.show();
            });
        }

        @Override
        public int getItemCount() {
            return cursor != null ? cursor.getCount() : 0;
        }

        public void swapCursor(Cursor newCursor) {
            if (cursor != null) cursor.close();
            cursor = newCursor;
            if (newCursor != null) {
                notifyDataSetChanged();
            }
        }

        public static class NoteViewHolder extends RecyclerView.ViewHolder {
            TextView tvNoteText;
            ImageButton btnDelete, btnEdit;

            public NoteViewHolder(@NonNull View itemView) {
                super(itemView);
                tvNoteText = itemView.findViewById(R.id.tvNoteText);
                btnDelete = itemView.findViewById(R.id.btnDelete);
                btnEdit = itemView.findViewById(R.id.btnEdit);
            }
        }
    }
    private void recognizeTextFromImageUri(com.google.mlkit.vision.common.InputImage image) {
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
