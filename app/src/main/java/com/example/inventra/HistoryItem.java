package com.example.inventra;

import com.google.firebase.Timestamp;

public class HistoryItem {

    public String itemId;
    public String name;
    public String action;      // BORROW / RETURN
    public String imageUrl;
    public String personName;
    public Timestamp timeStamp;

    public HistoryItem() {}

    public HistoryItem(String itemId, String name, String action, String imageUrl,
                       String personName, Timestamp timestamp) {
        this.itemId = itemId;
        this.name = name;
        this.action = action;
        this.imageUrl = imageUrl;
        this.personName = personName;
        this.timeStamp = timestamp;
    }

    public String getItemId() { return itemId; }
    public String getName() { return name; }
    public String getAction() { return action; }
    public String getImageUrl() { return imageUrl; }
    public String getPersonName() { return personName; }
    public Timestamp getTimeStamp() { return timeStamp; }
}