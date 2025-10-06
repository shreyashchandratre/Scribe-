package com.example.firebasedatabase5;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class InsertActivity extends AppCompatActivity {
    private FirebaseDatabase database;
    private MaterialButton btnAdd, btnCancel;
    private TextInputEditText title, content;
    private DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_insert);
        
        initializeViews();
        setupFirebase();
        setupListeners();
        setupWindowInsets();
    }

    private void initializeViews() {
        btnAdd = findViewById(R.id.btnAdd);
        btnCancel = findViewById(R.id.btnCancel);
        title = findViewById(R.id.etTitle);
        content = findViewById(R.id.etContent);
    }

    private void setupFirebase() {


        database = FirebaseDatabase.getInstance("https://fir-database-87680-default-rtdb.firebaseio.com/");
        reference = database.getReference("notes");
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d("FIREBASE_READ", snapshot.toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE_READ", "Error: " + error.getMessage());
            }
        });


    }

    private void setupListeners() {
        btnAdd.setOnClickListener(v -> addNote());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void addNote() {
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
        btnAdd.setEnabled(false);
        btnAdd.setText("Creating...");

        // Create note with timestamp
        String key = reference.push().getKey();
        Notes newNote = new Notes(titleText, contentText, key);
        
        reference.child(key).setValue(newNote)
                .addOnSuccessListener(aVoid -> {
                    Log.d("InsertActivity", "Note added successfully");
                    showSnackbar("Note created successfully!");
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e("InsertActivity", "Error adding note", e);
                    showSnackbar("Error creating note: " + e.getMessage());
                    btnAdd.setEnabled(true);
                    btnAdd.setText("Create Note");
                });
    }

    private void showSnackbar(String message) {
        Snackbar.make(findViewById(R.id.main), message, Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        // Check if there's unsaved content
        String titleText = title.getText().toString().trim();
        String contentText = content.getText().toString().trim();
        
        if (!TextUtils.isEmpty(titleText) || !TextUtils.isEmpty(contentText)) {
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