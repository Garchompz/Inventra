package com.example.inventra;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.inventra.databinding.ActivityItemDetailBinding;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ItemDetailActivity extends AppCompatActivity {

    private ActivityItemDetailBinding binding;
    private FirebaseFirestore db;

    private String docId;
    private String currentStatus;
    private String itemImageUrl;
    private String itemName;
    private String itemId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityItemDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();

        // Get data from intent
        docId = getIntent().getStringExtra("docId");
        itemName = getIntent().getStringExtra("name");
        itemId = getIntent().getStringExtra("id");
        String category = getIntent().getStringExtra("category");
        currentStatus = getIntent().getStringExtra("status");
        itemImageUrl = getIntent().getStringExtra("imageUrl");
        
        long registeredTime = getIntent().getLongExtra("registeredAt", 0);
        long lastReturnTime = getIntent().getLongExtra("lastReturnAt", 0);

        // Bind data
        binding.detailName.setText(itemName);
        binding.detailId.setText("ID: " + itemId);
        binding.detailCategory.setText("Category: " + category);
        
        binding.detailStatus.setText(currentStatus);
        if ("Available".equalsIgnoreCase(currentStatus)) {
            binding.detailStatus.setTextColor(0xFF2E7D32); // Green
        } else {
            binding.detailStatus.setTextColor(0xFFC62828); // Red
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
        String datesText = "";
        if (registeredTime > 0) {
            datesText += "Registered: " + sdf.format(new Date(registeredTime)) + "\n";
        }
        if (lastReturnTime > 0) {
            datesText += "Last Return: " + sdf.format(new Date(lastReturnTime));
        }
        binding.detailDates.setText(datesText);

        Glide.with(this)
                .load(itemImageUrl)
                .placeholder(R.drawable.img_no_image)
                .error(R.drawable.img_no_image)
                .centerCrop()
                .into(binding.detailImage);


        // Setup buttons
        updateButtons();

        binding.btnBorrow.setOnClickListener(v -> handleBorrow());
        binding.btnReturn.setOnClickListener(v -> handleReturn());
    }

    private void updateButtons() {
        if ("Available".equalsIgnoreCase(currentStatus)) {
            binding.btnBorrow.setEnabled(true);
            binding.btnReturn.setEnabled(false);
            binding.inputPersonName.setEnabled(true);
        } else {
            binding.btnBorrow.setEnabled(false);
            binding.btnReturn.setEnabled(true);
            binding.inputPersonName.setEnabled(false); // Can't change borrower when returning? Or maybe we need to know who returned it?
            // Usually return doesn't need input, just "Return".
        }
    }

    private void handleBorrow() {
        String personName = binding.inputPersonName.getText().toString().trim();
        if (TextUtils.isEmpty(personName)) {
            Toast.makeText(this, "Please enter borrower name", Toast.LENGTH_SHORT).show();
            return;
        }

        if (docId == null) {
            Toast.makeText(this, "Error: Item ID missing", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnBorrow.setEnabled(false); // Prevent double click

        // 1. Update Item status
        Map<String, Object> itemUpdates = new HashMap<>();
        itemUpdates.put("status", "Borrowed");

        db.collection("items").document(docId)
                .update(itemUpdates)
                .addOnSuccessListener(aVoid -> {
                    // 2. Add to History
                    addToHistory("BORROW", personName);
                    
                    Toast.makeText(this, "Item borrowed successfully", Toast.LENGTH_SHORT).show();
                    currentStatus = "Borrowed";
                    binding.detailStatus.setText(currentStatus);
                    binding.detailStatus.setTextColor(0xFFC62828);
                    updateButtons();
                    binding.inputPersonName.setText(""); // Clear input
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to borrow: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    binding.btnBorrow.setEnabled(true);
                });
    }

    private void handleReturn() {
        if (docId == null) return;
        
        binding.btnReturn.setEnabled(false);

        // 1. Update Item status
        Map<String, Object> itemUpdates = new HashMap<>();
        itemUpdates.put("status", "Available");
        itemUpdates.put("lastReturnAt", Timestamp.now());

        db.collection("items").document(docId)
                .update(itemUpdates)
                .addOnSuccessListener(aVoid -> {
                    // 2. Add to History
                    // For return, who is returning? Assuming same person or just "System" if we don't track returner name separately?
                    // Let's use "System" or maybe we should ask for name?
                    // For simplicity, let's use the name from input if provided, else "Unknown".
                    String personName = binding.inputPersonName.getText().toString().trim();
                    if (TextUtils.isEmpty(personName)) personName = "Unknown";
                    
                    addToHistory("RETURN", personName);

                    Toast.makeText(this, "Item returned successfully", Toast.LENGTH_SHORT).show();
                    currentStatus = "Available";
                    binding.detailStatus.setText(currentStatus);
                    binding.detailStatus.setTextColor(0xFF2E7D32);
                    updateButtons();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to return: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    binding.btnReturn.setEnabled(true);
                });
    }

    private void addToHistory(String action, String personName) {
        Map<String, Object> history = new HashMap<>();
        history.put("itemId", itemId);
        history.put("name", itemName);
        history.put("action", action);
        history.put("imageUrl", itemImageUrl);
        history.put("personName", personName);
        history.put("timeStamp", Timestamp.now());

        db.collection("history").add(history);
    }
}