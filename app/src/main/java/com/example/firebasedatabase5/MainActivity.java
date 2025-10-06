package com.example.firebasedatabase5;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity implements DeleteListner, Nadapter.OnNoteClickListener {
    private RecyclerView recyclerView;
    private Nadapter adapter;
    private List<Notes> list;
    private List<Notes> filteredList;
    private FloatingActionButton fabAdd;
    private EditText etSearch;
    private LinearLayout emptyState;
    private FirebaseDatabase firebaseDatabase;
    private DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupSearch();
        setupFirebase();
        setupWindowInsets();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recycler);
        fabAdd = findViewById(R.id.fabAdd);
        etSearch = findViewById(R.id.etSearch);
        emptyState = findViewById(R.id.emptyState);
        
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, InsertActivity.class);
            startActivity(intent);
        });
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }
    }

    private void setupRecyclerView() {
        list = new ArrayList<>();
        filteredList = new ArrayList<>();
        
        // Responsive grid layout
        int spanCount = getResources().getConfiguration().screenWidthDp >= 600 ? 3 : 2;
        RecyclerView.LayoutManager layoutManager = new GridLayoutManager(this, spanCount, RecyclerView.VERTICAL, false);
        recyclerView.setLayoutManager(layoutManager);
        
        adapter = new Nadapter(filteredList, MainActivity.this, this);
        recyclerView.setAdapter(adapter);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterNotes(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFirebase() {
        firebaseDatabase = FirebaseDatabase.getInstance("https://fir-database-87680-default-rtdb.firebaseio.com/");

        reference = firebaseDatabase.getReference("notes");
        
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();
                Log.d("recTag", "ONdata Change");
                
                for (DataSnapshot mydata : snapshot.getChildren()) {
                    Log.d("recTag", "For Loop");
                    Notes notes = mydata.getValue(Notes.class);
                    if (notes != null) {
                        notes.setKey(mydata.getKey());
                        list.add(notes);
                        Log.d("recTag", "Notes Added");
                    } else {
                        Log.d("recTag", "Notes Null");
                    }
                }
                
                // Sort by timestamp (newest first)
                Collections.sort(list, (n1, n2) -> Long.compare(n2.getTimestamp(), n1.getTimestamp()));
                
                filterNotes(etSearch.getText().toString());
                updateEmptyState();
                Log.d("recTag", "" + list.size());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("recTag", "onCancelled Change");
                showSnackbar("Error loading notes: " + error.getMessage());
            }
        });
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void filterNotes(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(list);
        } else {
            String lowerQuery = query.toLowerCase();
            for (Notes note : list) {
                if (note.getTitle().toLowerCase().contains(lowerQuery) ||
                    note.getContent().toLowerCase().contains(lowerQuery)) {
                    filteredList.add(note);
                }
            }
        }
        adapter.updateList(filteredList);
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (filteredList.isEmpty()) {
            if (list.isEmpty()) {
                emptyState.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                emptyState.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                showSnackbar("No notes found matching your search");
            }
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void showSnackbar(String message) {
        Snackbar.make(findViewById(R.id.main), message, Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_sort) {
            showSortDialog();
            return true;
        } else if (id == R.id.action_filter) {
            showFilterDialog();
            return true;
        } else if (id == R.id.action_settings) {
            // TODO: Implement settings
            showSnackbar("Settings coming soon!");
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }

    private void showSortDialog() {
        String[] options = {"Newest First", "Oldest First", "Title A-Z", "Title Z-A"};
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Sort Notes")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // Newest First
                            Collections.sort(list, (n1, n2) -> Long.compare(n2.getTimestamp(), n1.getTimestamp()));
                            break;
                        case 1: // Oldest First
                            Collections.sort(list, (n1, n2) -> Long.compare(n1.getTimestamp(), n2.getTimestamp()));
                            break;
                        case 2: // Title A-Z
                            Collections.sort(list, (n1, n2) -> n1.getTitle().compareToIgnoreCase(n2.getTitle()));
                            break;
                        case 3: // Title Z-A
                            Collections.sort(list, (n1, n2) -> n2.getTitle().compareToIgnoreCase(n1.getTitle()));
                            break;
                    }
                    filterNotes(etSearch.getText().toString());
                })
                .show();
    }

    private void showFilterDialog() {
        // TODO: Implement category and date filtering
        showSnackbar("Advanced filtering coming soon!");
    }

    @Override
    public void onDelete(String key) {
        reference.child(key).removeValue();
        showSnackbar("Note deleted");
    }

    @Override
    public void onNoteClick(Notes note) {
        // TODO: Implement note detail view
        showSnackbar("Opening note: " + note.getTitle());
    }
}