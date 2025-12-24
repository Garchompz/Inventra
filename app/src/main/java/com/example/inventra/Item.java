package com.example.inventra;

import com.google.firebase.Timestamp;

public class Item {

    public String name;
    public String itemId;
    public String category;
    public String status;
    public String imageUrl;

    public Timestamp registeredAt;
    public Timestamp lastReturnAt;

    // REQUIRED empty constructor for Firestore
    public Item() {}

    // --- GETTERS ---
    public String getName() {
        return name;
    }

    public String getItemId() {
        return itemId;
    }

    public String getCategory() {
        return category;
    }

    public String getStatus() {
        return status;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Timestamp getRegisteredAt() {
        return registeredAt;
    }

    public Timestamp getLastReturnAt() {
        return lastReturnAt;
    }

    private String docId;

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

}