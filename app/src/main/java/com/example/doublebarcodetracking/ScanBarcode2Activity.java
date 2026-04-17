package com.example.doublebarcodetracking;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class ScanBarcode2Activity extends AppCompatActivity {

    PreviewView previewView;
    Button btnScan;

    DatabaseReference databaseRef;

    String productId;   // 🔥 received from previous screen
    boolean isScanning = true;

    ToneGenerator toneGenerator;
    Vibrator vibrator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_barcode2);

        previewView = findViewById(R.id.previewView);
        btnScan = findViewById(R.id.btnScan);

        // 🔥 Get productId
        productId = getIntent().getStringExtra("productId");

        if (productId == null) {
            Toast.makeText(this, "No Product Selected!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Firebase
        databaseRef = FirebaseDatabase.getInstance().getReference("Tracking");

        toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        btnScan.setOnClickListener(v -> startCamera());
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder().build();

                imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(this), imageProxy -> {
                    if (isScanning) {
                        scanBarcode(imageProxy);
                    } else {
                        imageProxy.close();
                    }
                });

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        imageAnalysis);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void scanBarcode(ImageProxy imageProxy) {

        android.media.Image mediaImage = imageProxy.getImage();

        if (mediaImage != null) {

            InputImage image = InputImage.fromMediaImage(
                    mediaImage,
                    imageProxy.getImageInfo().getRotationDegrees()
            );

            BarcodeScanner scanner = BarcodeScanning.getClient();

            scanner.process(image)
                    .addOnSuccessListener(barcodes -> {
                        for (Barcode barcode : barcodes) {

                            String value = barcode.getRawValue();

                            if (value != null) {

                                isScanning = false;
                                playBeep();
                                vibrate();

                                handleDeskBarcode(value);
                                break;
                            }
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Scan Error", Toast.LENGTH_SHORT).show();
                        Log.e("SCAN_ERROR", e.getMessage());
                    })
                    .addOnCompleteListener(task -> imageProxy.close());

        } else {
            imageProxy.close();
        }
    }

    // 🔥 ONLY DESK BARCODE LOGIC
    private void handleDeskBarcode(String value) {

        if (!value.startsWith("B2")) {
            Toast.makeText(this, "❌ Invalid Desk Barcode", Toast.LENGTH_SHORT).show();

            // small delay even for invalid
            new android.os.Handler().postDelayed(() -> {
                isScanning = true;
            }, 1500);

            return;
        }

        saveToFirebase(productId, value);

        Toast.makeText(this,
                "📍 " + productId + " → " + value,
                Toast.LENGTH_SHORT).show();

        // 🔥 STOP scanning temporarily
        isScanning = false;

        // 🔥 DELAY (IMPORTANT)
        new android.os.Handler().postDelayed(() -> {
            isScanning = true;
        }, 3000); // 3 seconds delay
    }

    private void saveToFirebase(String productId, String deskId) {

        String date = new SimpleDateFormat("yyyy-MM-dd",
                Locale.getDefault()).format(new Date());

        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()).format(new Date());

        String status = "ARRIVED at " + deskId;

        String id = databaseRef.push().getKey();

        TrackingModel model = new TrackingModel(productId, deskId, time, status);

        if (id != null) {
            databaseRef.child(id).setValue(model)
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(this, "✅ Saved", Toast.LENGTH_SHORT).show()
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "❌ " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
        }

        //🔥 2. SAVE TO performance_logs
        DatabaseReference perfRef = FirebaseDatabase.getInstance().getReference("performance_logs");

        String logId = perfRef.push().getKey();

        HashMap<String, Object> map = new HashMap<>();
        map.put("date", date);
        map.put("employeeId", "E101"); // later dynamic
        map.put("productId", productId);
        map.put("deskId", deskId);
        map.put("time", time);

        if (logId != null) {
            perfRef.child(logId).setValue(map)
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(this, "✅ Performance Saved", Toast.LENGTH_SHORT).show()
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "❌ " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        }
    }

    private void playBeep() {
        if (toneGenerator != null) {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 150);
        }
    }

    private void vibrate() {
        if (vibrator != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                        VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE)
                );
            } else {
                vibrator.vibrate(150);
            }
        }
    }
}