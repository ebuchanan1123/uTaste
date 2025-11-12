package com.seg2505.uTaste.fragments.chef;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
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
import com.seg2505.uTaste.utils.DialogUtils;
import com.seg2505.uTaste.utils.IngredientAdditionHelper;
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
//    private FloatingActionButton fabAddIngredient;
    private FloatingActionButton fabScan;
    private IngredientAdditionHelper ingredientAdditionHelper;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ingredientViewModel = new ViewModelProvider(requireActivity()).get(IngredientViewModel.class);
        ingredientAdditionHelper = new IngredientAdditionHelper(requireContext(), ingredientViewModel, getLayoutInflater());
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

//        fabAddIngredient = view.findViewById(R.id.fab_add_ingredient_manual);
        fabScan = view.findViewById(R.id.fab_scan_bar);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // This single observer will now handle updates from the search query
        ingredientViewModel.getFilteredIngredients().observe(getViewLifecycleOwner(), ingredients -> {
            Log.d("IngredientsListFragment", "Received new list of ingredients: " + ingredients);
            if (ingredients != null) {
                ingredientAdapter.submitList(ingredients);
            }
        });

        ingredientViewModel.getDoCreateNewIngredientAction().observe(getViewLifecycleOwner(), doCreate -> {
            if (doCreate) {
                navigateToBarScanner();
                ingredientViewModel.consumeDoCreateNewIngredientAction();
            }
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false; // No action on submit
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Simply update the filter in the ViewModel. The LiveData observer will handle the rest.
                ingredientViewModel.setFilter(newText);
                return true;
            }
        });


        // Show ingredient details
        ingredientAdapter.setOnIngredientClickListener(ingredient -> DialogUtils.showIngredientDetailsDialog(requireContext(), ingredient));

        ingredientAdapter.setOnIngredientEditListener(this::showEditIngredientDialog);

        ingredientAdapter.setOnIngredientDeleteListener(this::showDeleteConfirmationDialog);

        // Add ingredient manually
//        fabAddIngredient.setOnClickListener(v -> showAddIngredientDialog());

        // Scan Barcode
        fabScan.setOnClickListener(v -> navigateToBarScanner());

        ingredientViewModel.getScannedQrCode().observe(getViewLifecycleOwner(), barcode -> {
            if (barcode != null && !barcode.isEmpty()) {
                handleScannedBarCode(barcode);
                ingredientViewModel.clearScannedQrCode(); // Consume the event
            }
        });
    }

    /**
     * Navigate to Bar Scanner fragment
     */
    private void navigateToBarScanner() {
        NavHostFragment.findNavController(this).navigate(R.id.action_ingredientsListFragment_to_barScannerFragment);
    }

    /**
     * Handle scanned barcode - check if exists or create new
     */
    private void handleScannedBarCode(String barcode) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                // Check if ingredient with this barcode already exists
                Boolean exists = ingredientViewModel.ingredientExistsWithQrCode(barcode).get();

                requireActivity().runOnUiThread(() -> {
                    if (Boolean.TRUE.equals(exists)) {
                        Toast.makeText(requireContext(),
                                "Ingredient with this barcode already exists!",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        ingredientAdditionHelper.showAddIngredientWithBarcodeDialog(barcode, null);
                    }
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(),
                                "Error checking barcode: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    /**
     * Show dialog to add ingredient manually
     */
    private void showAddIngredientDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_ingredient, null);
        EditText etName = dialogView.findViewById(R.id.et_ingredient_name);
        EditText etQrCode = dialogView.findViewById(R.id.et_barcode);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Add Ingredient Manually")
                .setView(dialogView)
                .setPositiveButton("Add", null)
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String barcodeInput = etQrCode.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }

            String barcode = barcodeInput.isEmpty() ?
                    "MANUAL_" + System.currentTimeMillis() : barcodeInput;

            Ingredient newIngredient = new Ingredient(barcode, name);
            ingredientViewModel.insertIngredient(newIngredient);
            dialog.dismiss();
        });
    }

    /**
     * Show dialog to edit ingredient
     */
    private void showEditIngredientDialog(Ingredient ingredient) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_ingredient, null);
        EditText etName = dialogView.findViewById(R.id.et_ingredient_name);
        EditText etBarcode = dialogView.findViewById(R.id.et_barcode);

        LinearLayout loadingLayout = dialogView.findViewById(R.id.loading_layout);
        LinearLayout contentLayout = dialogView.findViewById(R.id.content_layout);

        loadingLayout.setVisibility(View.GONE);
        contentLayout.setVisibility(View.VISIBLE);


        etName.setText(ingredient.getName());
        etBarcode.setText(ingredient.getBarcodeId());
        etBarcode.setEnabled(false);


        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Edit Ingredient")
                .setView(dialogView)
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String barcode = etBarcode.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }

        Ingredient updated = new Ingredient(ingredient);
        updated.setName(name);
        updated.setBarcodeId(barcode.isEmpty() ? null : barcode);
        updated.setLastModified(new java.util.Date());
        updated.setId(ingredient.getId());
        ingredientViewModel.updateIngredient(updated);
            dialog.dismiss();
        });
    }

    private void showDeleteConfirmationDialog(Ingredient ingredient) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Ingredient")
                .setMessage("Are you sure you want to delete \"" + ingredient.getName() + "\"?")
                .setPositiveButton("DELETE", (dialog, which) -> {
                    ingredientViewModel.deleteIngredient(ingredient);
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }
}
