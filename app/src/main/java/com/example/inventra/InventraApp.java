package com.example.inventra;

import android.app.Application;
import com.google.firebase.FirebaseApp;

public class InventraApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize Firebase manually
        FirebaseApp.initializeApp(this);
    }
}