package com.example.doublebarcodetracking;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.Image;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import java.util.concurrent.ExecutionException;

public class ScannerActivity extends AppCompatActivity {

    private PreviewView previewView;
    private BarcodeScanner barcodeScanner;
    private DatabaseReference databaseReference;

    private boolean isScanned = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scanner);

        previewView = findViewById(R.id.previewView);
        barcodeScanner = BarcodeScanning.getClient();
        databaseReference = FirebaseDatabase.getInstance().getReference();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, 101);
        }
    }

    private void startCamera() {

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(this),
                        this::processImageProxy);

                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);

            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, "Camera start failed", Toast.LENGTH_SHORT).show();
            }

        }, ContextCompat.getMainExecutor(this));
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void processImageProxy(ImageProxy imageProxy) {

        Image mediaImage = imageProxy.getImage();
        if (mediaImage == null || isScanned) {
            imageProxy.close();
            return;
        }

        InputImage image = InputImage.fromMediaImage(mediaImage, imageProxy.getImageInfo().getRotationDegrees());

        barcodeScanner.process(image)
                .addOnSuccessListener(barcodes -> {
                    for (Barcode barcode : barcodes) {
                        String value = barcode.getRawValue();
                        if (value != null && !isScanned) {
                            isScanned = true;
                            Log.d("BARCODE", "Scanned: " + value);
                            fetchProductFromDatabase(value);
                            break;
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e("BARCODE", "Scan failed", e))
                .addOnCompleteListener(task -> imageProxy.close());
    }

    private void fetchProductFromDatabase(String barcodeValue) {

        databaseReference.child("Products").child(barcodeValue)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {

                        // FETCH USING THE EXACT KEYS FROM YOUR DATABASE
                        String productID = snapshot.child("product_ID").getValue(String.class);
                        String name = snapshot.child("productName").getValue(String.class);
                        String model = snapshot.child("model").getValue(String.class);
                        String category = snapshot.child("category").getValue(String.class);
                        String batch = snapshot.child("batchNumber").getValue(String.class);
                        String manufacturedDate = snapshot.child("manufacturedDate").getValue(String.class);

                        // Send to ProductDetailsActivity
                        Intent intent = new Intent(ScannerActivity.this, ProductDetailsActivity.class);
                        intent.putExtra("productId", productID);
                        intent.putExtra("productName", name);
                        intent.putExtra("model", model);
                        intent.putExtra("category", category);
                        intent.putExtra("batchNumber", batch);
                        intent.putExtra("manufacturedDate", manufacturedDate);

                        startActivity(intent);

                    } else {
                        Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
                        isScanned = false; // allow retry
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Database error", Toast.LENGTH_SHORT).show();
                    isScanned = false;
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (barcodeScanner != null) {
            barcodeScanner.close();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101 && grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}