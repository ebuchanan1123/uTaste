package com.seg2505.uTaste.fragments.chef;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.google.zxing.ResultPoint;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.IngredientViewModel;

import java.util.List;

/**
 * Fragment for scanning QR codes using ZXing library
 * Includes manual entry option for testing on emulator
 */
public class QRScannerFragment extends Fragment {

    private DecoratedBarcodeView barcodeView;
    private IngredientViewModel ingredientViewModel;
    private boolean hasScanned = false;
    private Button btnManualEntry;
    private Button btnCancel;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startScanning();
                } else {
                    Toast.makeText(requireContext(),
                            "Camera permission is required to scan QR codes",
                            Toast.LENGTH_LONG).show();
                    navigateBack();
                }
            });

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ingredientViewModel = new ViewModelProvider(requireActivity()).get(IngredientViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_qr_scanner, container, false);
        barcodeView = view.findViewById(R.id.barcode_scanner);
        btnManualEntry = view.findViewById(R.id.btnManualEntry);
        btnCancel = view.findViewById(R.id.btnCancel);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Setup manual entry button (for testing on emulator)
        btnManualEntry.setOnClickListener(v -> showManualEntryDialog());

        // Setup cancel button
        btnCancel.setOnClickListener(v -> navigateBack());

        // Check camera permission
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startScanning();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    /**
     * Show dialog for manual QR code entry
     */
    private void showManualEntryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Manual QR Entry");
        builder.setMessage("Enter a QR code for testing:\n(e.g., TOMATO123, CARROT456)");

        // Create EditText for input
        final EditText input = new EditText(requireContext());
        input.setHint("QR Code (e.g., TOMATO123)");
        input.setPadding(50, 30, 50, 30);
        builder.setView(input);

        // Add buttons
        builder.setPositiveButton("Scan", (dialog, which) -> {
            String qrCode = input.getText().toString().trim().toUpperCase();

            if (qrCode.isEmpty()) {
                Toast.makeText(requireContext(),
                        "Please enter a QR code",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // If no specific format, add a random number
            if (!qrCode.matches(".*\\d+.*")) {
                qrCode = qrCode + System.currentTimeMillis() % 1000;
            }

            // Process as if it was scanned
            hasScanned = true;
            handleScannedCode(qrCode);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        // Show suggestions
        builder.setNeutralButton("Examples", (dialog, which) -> {
            showExamplesDialog();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    /**
     * Show examples of QR codes for testing
     */
    private void showExamplesDialog() {
        String examples = "Try these example QR codes:\n\n" +
                "• TOMATO123\n" +
                "• CARROT456\n" +
                "• ONION789\n" +
                "• GARLIC012\n" +
                "• POTATO345\n" +
                "• LETTUCE678\n\n" +
                "Or enter any text followed by numbers!";

        new AlertDialog.Builder(requireContext())
                .setTitle("QR Code Examples")
                .setMessage(examples)
                .setPositiveButton("OK", (dialog, which) -> showManualEntryDialog())
                .show();
    }

    /**
     * Start the barcode scanning
     */
    private void startScanning() {
        barcodeView.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                if (result != null && result.getText() != null && !hasScanned) {
                    hasScanned = true; // Prevent multiple scans
                    handleScannedCode(result.getText());
                }
            }

            @Override
            public void possibleResultPoints(List<ResultPoint> resultPoints) {
            }
        });
    }

    /**
     * Handle the scanned QR code (works for both real scan and manual entry)
     * @param qrCode The scanned QR code text
     */
    private void handleScannedCode(String qrCode) {

        if (barcodeView != null) {
            barcodeView.pause();
        }

        ingredientViewModel.setScannedQrCode(qrCode);

        Toast.makeText(requireContext(), "Scanned: " + qrCode, Toast.LENGTH_SHORT).show();

        navigateBack();
    }

    /**
     * Navigate back to the ingredients list
     */
    private void navigateBack() {
        NavHostFragment.findNavController(this).popBackStack();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (barcodeView != null) {
            barcodeView.resume();
        }

        hasScanned = false;
    }

    @Override
    public void onPause() {
        super.onPause();
        if (barcodeView != null) {
            barcodeView.pause();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (barcodeView != null) {
            barcodeView.pause();
        }
    }
}