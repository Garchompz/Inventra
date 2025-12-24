package com.example.inventra;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.LinearLayout;


import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import android.content.Intent;
import android.widget.Button;


public class InventoryActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    InventoryAdapter adapter;
    List<Item> itemList = new ArrayList<>();
    FirebaseFirestore db;

    TextInputEditText searchInput;
    Chip chipAll, chipAvailable, chipBorrowed;

    LinearLayout emptyStateLayout;

    String currentStatusFilter = "ALL";



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        Button btnHistory = findViewById(R.id.btnHistory);

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(InventoryActivity.this, HistoryActivity.class);
            startActivity(intent);
        });


        searchInput = findViewById(R.id.searchInput);
        chipAll = findViewById(R.id.chipAll);
        chipAvailable = findViewById(R.id.chipAvailable);
        chipBorrowed = findViewById(R.id.chipBorrowed);

        emptyStateLayout = findViewById(R.id.emptyStateLayout);


        recyclerView = findViewById(R.id.inventoryRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new InventoryAdapter(itemList);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString(), currentStatusFilter);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        chipAll.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) {
                currentStatusFilter = "ALL";
                if(searchInput.getText() != null)
                     adapter.filter(searchInput.getText().toString(), currentStatusFilter);
                else
                     adapter.filter("", currentStatusFilter);
            }
        });

        chipAvailable.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) {
                currentStatusFilter = "Available";
                if(searchInput.getText() != null)
                    adapter.filter(searchInput.getText().toString(), currentStatusFilter);
                else
                    adapter.filter("", currentStatusFilter);
            }
        });

        chipBorrowed.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) {
                currentStatusFilter = "Borrowed";
                if(searchInput.getText() != null)
                    adapter.filter(searchInput.getText().toString(), currentStatusFilter);
                else
                    adapter.filter("", currentStatusFilter);
            }
        });


        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadItems();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadItems();
    }


    private void loadItems() {
        db.collection("items")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Item> loadedItems = new ArrayList<>();

                    for (var doc : queryDocumentSnapshots) {
                        Item item = doc.toObject(Item.class);
                        item.setDocId(doc.getId());
                        loadedItems.add(item);
                    }

                    adapter.setItems(loadedItems);
                    updateEmptyState();
                });
    }

    private void updateEmptyState() {
        if (adapter.isEmpty()) {
            emptyStateLayout.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyStateLayout.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }



}