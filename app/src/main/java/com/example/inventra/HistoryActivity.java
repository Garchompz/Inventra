package com.example.inventra;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    // Views from activity_history.xml
    private TextInputEditText searchInput;
    Chip chipAll, chipBorrow, chipReturn;
    private RecyclerView recyclerView;
    private LinearLayout emptyLayout;

    private HistoryAdapter adapter;
    private FirebaseFirestore db;

    private String currentFilter = "ALL";
    private List<HistoryItem> fullList = new ArrayList<>();
    private List<HistoryItem> displayList = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Initialize Views
        recyclerView = findViewById(R.id.historyRecycler);
        emptyLayout = findViewById(R.id.historyEmptyLayout);
        searchInput = findViewById(R.id.searchInput);

        chipAll = findViewById(R.id.chipAll);
        chipBorrow = findViewById(R.id.chipBorrow);
        chipReturn = findViewById(R.id.chipReturn);

        // Back button
//        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Setup Search Listener
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilterAndSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        chipAll.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) {
                currentFilter = "ALL";
                applyFilterAndSearch();
            }
        });

        chipBorrow.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) {
                currentFilter = "BORROW";
                applyFilterAndSearch();
            }
        });

        chipReturn.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) {
                currentFilter = "RETURN";
                applyFilterAndSearch();
            }
        });

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistoryAdapter(displayList);
        recyclerView.setAdapter(adapter);

        // Initialize Firestore and load data
        db = FirebaseFirestore.getInstance();
        loadHistory();
    }

    private void loadHistory() {
        db.collection("history")
                .orderBy("timeStamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    fullList.clear();
                    for (var doc : queryDocumentSnapshots) {
                        HistoryItem item = doc.toObject(HistoryItem.class);
                        if (item != null) {
                            fullList.add(item);
                        }
                    }
                    applyFilterAndSearch();
                });
    }

    private void applyFilterAndSearch() {
        displayList.clear();
        String query = searchInput.getText() != null ? searchInput.getText().toString().toLowerCase().trim() : "";

        for (HistoryItem item : fullList) {
            // Filter by action (BORROW/RETURN/ALL)
            boolean matchesFilter =
                    currentFilter.equals("ALL") ||
                            (item.action != null && item.action.equalsIgnoreCase(currentFilter));

            // Filter by search query
            boolean matchesSearch = query.isEmpty() ||
                    (item.name != null && item.name.toLowerCase().contains(query)) ||
                    (item.itemId != null && item.itemId.toLowerCase().contains(query));

            if (matchesFilter && matchesSearch) {
                displayList.add(item);
            }
        }

        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (displayList.isEmpty()) {
            emptyLayout.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyLayout.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}