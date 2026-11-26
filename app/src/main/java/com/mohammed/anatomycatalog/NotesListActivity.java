package com.mohammed.anatomycatalog;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.anatomycatalog.DatabaseHelper;
import com.mohammed.anatomycatalog.databinding.ActivityNotesListBinding;

public class NotesListActivity extends AppCompatActivity {

    private ActivityNotesListBinding binding;
    private NotesAdapter adapter;
    private DatabaseHelper dbHelper;
    private String organName;
    private String currentUsername = "user";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityNotesListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        organName = getIntent().getStringExtra("ORGAN_NAME");
        if (organName != null) {
            organName = organName.trim();
        } else {
            organName = "العضو";
        }

        binding.tvTitle.setText("ملاحظات: " + organName);

        dbHelper = new DatabaseHelper(this);
        binding.rvNotes.setLayoutManager(new LinearLayoutManager(this));

        Cursor cursor = dbHelper.getNotesByOrgan(organName, currentUsername);
        adapter = new NotesAdapter(this, cursor);
        binding.rvNotes.setAdapter(adapter);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
    }

    public void refreshNotesList() {
        Cursor newCursor = dbHelper.getNotesByOrgan(organName, currentUsername);
        if (adapter != null) {
            adapter.swapCursor(newCursor);
        }
    }
}