package com.seg2505.uTaste.fragments.chef;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.Ingredient;
import com.seg2505.uTaste.data.IngredientViewModel;
import com.seg2505.uTaste.fragments.chef.adapters.IngredientAdapter;
import com.seg2505.uTaste.utils.KeyboardDismisser;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fragment to display and manage all scanned ingredients
 * Provides CRUD operations: Create, Read, Update, Delete.
 * Same pattern as RecipesListFragment
 */
public class IngredientsListFragment extends Fragment {

    private IngredientViewModel ingredientViewModel;
    private IngredientAdapter ingredientAdapter;
    private RecyclerView recyclerView;
    private SearchView searchView;
    private FloatingActionButton fabAddIngredient;
    private FloatingActionButton fabScanQR;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ingredientViewModel = new ViewModelProvider(requireActivity()).get(IngredientViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ingredients_list, container, false);

        new KeyboardDismisser(requireActivity(), List.of(view));

        recyclerView = view.findViewById(R.id.recycler_view_ingredients);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        ingredientAdapter = new IngredientAdapter(getContext());
        recyclerView.setAdapter(ingredientAdapter);

        searchView = view.findViewById(R.id.search_view_ingredients);

        fabAddIngredient = view.findViewById(R.id.fab_add_ingredient_manual);
        fabScanQR = view.findViewById(R.id.fab_scan_qr);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ingredientViewModel.getAllIngredients().observe(getViewLifecycleOwner(), ingredients -> {
            if (ingredients != null) {
                ingredientAdapter.submitList(ingredients);
            }
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText == null || newText.trim().isEmpty()) {
                    // Show all ingredients
                    ingredientViewModel.getAllIngredients().observe(getViewLifecycleOwner(), ingredients -> {
                        if (ingredients != null) {
                            ingredientAdapter.submitList(ingredients);
                        }
                    });
                } else {
                    // Search ingredients
                    ingredientViewModel.searchIngredients(newText).observe(getViewLifecycleOwner(), ingredients -> {
                        if (ingredients != null) {
                            ingredientAdapter.submitList(ingredients);
                        }
                    });
                }
                return true;
            }
        });


        ingredientAdapter.setOnIngredientClickListener(ingredient -> {
            // Show ingredient details
            showIngredientDetailsDialog(ingredient);
        });

        ingredientAdapter.setOnIngredientEditListener(ingredient -> {
            // Edit ingredient
            showEditIngredientDialog(ingredient);
        });

        ingredientAdapter.setOnIngredientDeleteListener(ingredient -> {
            // Delete ingredient with confirmation
            showDeleteConfirmationDialog(ingredient);
        });

        // Add ingredient manually
        fabAddIngredient.setOnClickListener(v -> {
            showAddIngredientDialog();
        });

        // Scan QR Code
        fabScanQR.setOnClickListener(v -> {
            navigateToQRScanner();
        });

        ingredientViewModel.getScannedQrCode().observe(getViewLifecycleOwner(), qrCode -> {
            if (qrCode != null && !qrCode.isEmpty()) {
                handleScannedQRCode(qrCode);
                ingredientViewModel.clearScannedQrCode(); // Consume the event
            }
        });
    }

    /**
     * Navigate to QR Scanner fragment
     */
    private void navigateToQRScanner() {
        NavHostFragment.findNavController(this).navigate(R.id.action_ingredientsListFragment_to_qrScannerFragment);
    }

    /**
     * Handle scanned QR code - check if exists or create new
     */
    private void handleScannedQRCode(String qrCode) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                // Check if ingredient with this QR code already exists
                Boolean exists = ingredientViewModel.ingredientExistsWithQrCode(qrCode).get();

                requireActivity().runOnUiThread(() -> {
                    if (Boolean.TRUE.equals(exists)) {
                        Toast.makeText(requireContext(),
                                "Ingredient with this QR code already exists!",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        showAddIngredientWithQRDialog(qrCode);
                    }
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(),
                                "Error checking QR code: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    /**
     * Show dialog to add ingredient with scanned QR code
     */
    private void showAddIngredientWithQRDialog(String qrCode) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_ingredient, null);
        EditText etName = dialogView.findViewById(R.id.et_ingredient_name);
        EditText etQrCode = dialogView.findViewById(R.id.et_qr_code);

        etQrCode.setText(qrCode);
        etQrCode.setEnabled(false);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Add Scanned Ingredient")
                .setView(dialogView)
                .setPositiveButton("Add", null)
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }

            Ingredient newIngredient = new Ingredient(qrCode, name);
            ingredientViewModel.insertIngredient(newIngredient);
            Toast.makeText(requireContext(), "Ingredient added!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
    }

    /**
     * Show dialog to add ingredient manually
     */
    private void showAddIngredientDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_ingredient, null);
        EditText etName = dialogView.findViewById(R.id.et_ingredient_name);
        EditText etQrCode = dialogView.findViewById(R.id.et_qr_code);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Add Ingredient Manually")
                .setView(dialogView)
                .setPositiveButton("Add", null)
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String qrCodeInput = etQrCode.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }

            String qrCode = qrCodeInput.isEmpty() ?
                    "MANUAL_" + System.currentTimeMillis() : qrCodeInput;

            Ingredient newIngredient = new Ingredient(qrCode, name);
            ingredientViewModel.insertIngredient(newIngredient);
            Toast.makeText(requireContext(), "Ingredient added!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
    }

    /**
     * Show dialog to edit ingredient
     */
    private void showEditIngredientDialog(Ingredient ingredient) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_ingredient, null);
        EditText etName = dialogView.findViewById(R.id.et_ingredient_name);
        EditText etQrCode = dialogView.findViewById(R.id.et_qr_code);

        etName.setText(ingredient.getName());
        etQrCode.setText(ingredient.getQrCodeId());

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Edit Ingredient")
                .setView(dialogView)
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String qrCode = etQrCode.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }

            ingredient.setName(name);
            ingredient.setQrCodeId(qrCode.isEmpty() ? null : qrCode);
            ingredientViewModel.updateIngredient(ingredient);
            Toast.makeText(requireContext(), "Ingredient updated!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
    }

    /**
     * Show ingredient details dialog
     */
    private void showIngredientDetailsDialog(Ingredient ingredient) {
        String message = "Name: " + ingredient.getName() + "\n" +
                "QR Code: " + (ingredient.getQrCodeId() != null ? ingredient.getQrCodeId() : "N/A") + "\n" +
                "Created: " + ingredient.getCreatedAt() + "\n" +
                "Modified: " + ingredient.getLastModified();

        new AlertDialog.Builder(requireContext())
                .setTitle("Ingredient Details")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showDeleteConfirmationDialog(Ingredient ingredient) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Ingredient")
                .setMessage("Are you sure you want to delete \"" + ingredient.getName() + "\"?")
                .setPositiveButton("DELETE", (dialog, which) -> {
                    ingredientViewModel.deleteIngredient(ingredient);
                    Toast.makeText(requireContext(), "Ingredient deleted!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }
}