package com.example.firebasedatabase5;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class UpdateActivity extends AppCompatActivity {
    private TextInputEditText title;
    private TextInputEditText content;
    private MaterialButton btnEdit, btnCancel;
    private String noteKey;
    private FirebaseDatabase firebaseDatabase;
    private DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update);
        
        initializeViews();
        setupFirebase();
        loadNoteData();
        setupListeners();
        setupWindowInsets();
    }

    private void initializeViews() {
        title = findViewById(R.id.etTitle);
        content = findViewById(R.id.etContent);
        btnEdit = findViewById(R.id.btnEdit);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void setupFirebase() {
        firebaseDatabase = FirebaseDatabase.getInstance("https://fir-database-87680-default-rtdb.firebaseio.com/");
        reference = firebaseDatabase.getReference("notes");

    }

    private void loadNoteData() {
        noteKey = getIntent().getStringExtra("key");
        String strTitle = getIntent().getStringExtra("title");
        String strContent = getIntent().getStringExtra("content");
        
        if (strTitle != null) title.setText(strTitle);
        if (strContent != null) content.setText(strContent);
    }

    private void setupListeners() {
        btnEdit.setOnClickListener(v -> updateNote());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void updateNote() {
        String titleText = title.getText().toString().trim();
        String contentText = content.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(titleText)) {
            title.setError("Title is required");
            title.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(contentText)) {
            content.setError("Content is required");
            content.requestFocus();
            return;
        }

        // Show loading state
        btnEdit.setEnabled(false);
        btnEdit.setText("Updating...");

        // Update note with new timestamp
        Notes updatedNote = new Notes(titleText, contentText, noteKey);
        updatedNote.setTimestamp(System.currentTimeMillis());
        
        reference.child(noteKey).setValue(updatedNote)
                .addOnSuccessListener(aVoid -> {
                    Log.d("UpdateActivity", "Note updated successfully");
                    showSnackbar("Note updated successfully!");
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e("UpdateActivity", "Error updating note", e);
                    showSnackbar("Error updating note: " + e.getMessage());
                    btnEdit.setEnabled(true);
                    btnEdit.setText("Update Note");
                });
    }

    private void showSnackbar(String message) {
        Snackbar.make(findViewById(R.id.main), message, Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        // Check if there are unsaved changes
        String titleText = title.getText().toString().trim();
        String contentText = content.getText().toString().trim();
        String originalTitle = getIntent().getStringExtra("title");
        String originalContent = getIntent().getStringExtra("content");
        
        if (!titleText.equals(originalTitle) || !contentText.equals(originalContent)) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Discard Changes?")
                    .setMessage("You have unsaved changes. Are you sure you want to discard them?")
                    .setPositiveButton("Discard", (dialog, which) -> finish())
                    .setNegativeButton("Keep Editing", null)
                    .show();
        } else {
            super.onBackPressed();
        }
    }
}