package com.example.inventra.ui.register;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.inventra.databinding.FragmentRegisterBinding;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

import java.util.Collections;
import java.util.List;

public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;
    private DecoratedBarcodeView barcodeView;

    // Permission launcher for Camera
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    barcodeView.resume();
                } else {
                    Toast.makeText(getContext(), "Camera permission required", Toast.LENGTH_LONG).show();
                }
            });

    // Callback for when a QR code is found
    private final BarcodeCallback callback = new BarcodeCallback() {
        @Override
        public void barcodeResult(BarcodeResult result) {
            // Check if result is valid
            if (result.getText() == null || result.getText().isEmpty()) {
                return;
            }

            // Log to console just to be sure
            android.util.Log.d("QRScan", "Result: " + result.getText());

            // --- THIS IS THE FIX ---
            // Force the code inside here to run on the UI thread
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {

                    // Stop the camera preview so we don't scan it 10 times in a row
                    barcodeView.pause();

                    Toast.makeText(getContext(), "Scanned: " + result.getText(), Toast.LENGTH_SHORT).show();
                });
            }
        }
    };

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // 1. Initialize the scanner view
        barcodeView = binding.barcodeScanner; // Accessing the view from XML

        barcodeView.getStatusView().setText("");

//        barcodeView.getBarcodeView().setDecoderFactory(new com.journeyapps.barcodescanner.DefaultDecoderFactory(Collections.singletonList(BarcodeFormat.QR_CODE)));

        // 2. Check permissions immediately
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            barcodeView.resume();

            // 3. Start decoding
            barcodeView.decodeContinuous(callback);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        barcodeView.pause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}