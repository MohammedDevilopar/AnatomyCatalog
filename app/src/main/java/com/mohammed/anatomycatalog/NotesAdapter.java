package com.mohammed.anatomycatalog;

import android.app.AlertDialog;
import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.anatomycatalog.DatabaseHelper;
import com.mohammed.anatomycatalog.databinding.ActivityItemNoteBinding;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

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

        ActivityItemNoteBinding binding = ActivityItemNoteBinding.inflate(LayoutInflater.from(context), parent, false);
        return new NoteViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        if (!cursor.moveToPosition(position)) return;

        final int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        String noteText = cursor.getString(cursor.getColumnIndexOrThrow("note_text"));

        holder.binding.tvNoteText.setText(noteText);

        holder.binding.btnDelete.setOnClickListener(v -> {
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

        holder.binding.btnEdit.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("تعديل الملاحظة");
            final EditText input = new EditText(context);
            input.setText(holder.binding.tvNoteText.getText().toString());
            builder.setView(input);

            builder.setPositiveButton("تعديل", (dialog, which) -> {
                String newText = input.getText().toString().trim();
                if (!newText.isEmpty()) {
                    if (dbHelper.updateNote(id, newText)) {
                        Toast.makeText(context, "تم التعديل بنجاح", Toast.LENGTH_SHORT).show();
                        ((NotesListActivity) context).refreshNotesList();
                    }
                }
            });
            builder.setNegativeButton("إلغاء", null);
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
        ActivityItemNoteBinding binding;

        public NoteViewHolder(@NonNull ActivityItemNoteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}