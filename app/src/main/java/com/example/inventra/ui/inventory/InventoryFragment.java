package com.example.inventra.ui.inventory;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.inventra.HistoryActivity;
import com.example.inventra.InventoryAdapter;
import com.example.inventra.Item;
import com.example.inventra.databinding.FragmentInventoryBinding;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.util.ArrayList;
import java.util.List;

public class InventoryFragment extends Fragment {

    private FragmentInventoryBinding binding;
    private InventoryAdapter adapter;
    private List<Item> itemList = new ArrayList<>();
    private FirebaseFirestore db;
    private String currentStatusFilter = "ALL";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInventoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Setup History Button
        binding.btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), HistoryActivity.class);
            startActivity(intent);
        });

        // Setup RecyclerView
        binding.inventoryRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new InventoryAdapter(itemList);
        binding.inventoryRecycler.setAdapter(adapter);

        // Setup Search
        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (adapter != null) {
                    adapter.filter(s.toString(), currentStatusFilter);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Setup Chips
        binding.chipAll.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) {
                currentStatusFilter = "ALL";
                filterAdapter();
            }
        });

        binding.chipAvailable.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) {
                currentStatusFilter = "Available";
                filterAdapter();
            }
        });

        binding.chipBorrowed.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) {
                currentStatusFilter = "Borrowed";
                filterAdapter();
            }
        });

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();
        loadItems();
    }

    private void filterAdapter() {
        if (binding != null && adapter != null) {
            String query = binding.searchInput.getText() != null ? binding.searchInput.getText().toString() : "";
            adapter.filter(query, currentStatusFilter);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Data is loaded in onViewCreated, onResume will be called after that.
        // If you want to refresh on every return, you can call loadItems() here.
        // Calling it in onViewCreated is often sufficient for initial load.
        // loadItems(); 
    }

    private void loadItems() {
        if (db == null) return;
        db.collection("items")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!isAdded() || binding == null) return; // Check if fragment is still alive
                    List<Item> loadedItems = new ArrayList<>();
                    for (var doc : queryDocumentSnapshots) {
                        try {
                            Item item = doc.toObject(Item.class);
                            if (item != null) {
                                item.setDocId(doc.getId());
                                loadedItems.add(item);
                            }
                        } catch (Exception e) {
                            Log.e("InventoryFragment", "Error parsing document: " + doc.getId(), e);
                        }
                    }
                    adapter.setItems(loadedItems);
                    updateEmptyState();
                })
                .addOnFailureListener(e -> {
                     if (!isAdded()) return;
                     Log.e("InventoryFragment", "Error loading items from Firestore", e);
                });
    }

    private void updateEmptyState() {
        if (binding == null || adapter == null) return;
        if (adapter.isEmpty()) {
            binding.emptyStateLayout.setVisibility(View.VISIBLE);
            binding.inventoryRecycler.setVisibility(View.GONE);
        } else {
            binding.emptyStateLayout.setVisibility(View.GONE);
            binding.inventoryRecycler.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // Important for fragments to avoid memory leaks
    }
}
