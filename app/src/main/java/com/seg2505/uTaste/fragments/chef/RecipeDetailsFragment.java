package com.seg2505.uTaste.fragments.chef;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.Ingredient;
import com.seg2505.uTaste.data.IngredientViewModel;
import com.seg2505.uTaste.data.Recipe;
import com.seg2505.uTaste.data.RecipeIngredient;
import com.seg2505.uTaste.data.RecipeIngredientWithIngredient;
import com.seg2505.uTaste.fragments.chef.adapters.ImageAdapter;
import com.seg2505.uTaste.fragments.chef.adapters.OnlineImageAdapter;
import com.seg2505.uTaste.fragments.chef.adapters.RecipeIngredientsAdapter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecipeDetailsFragment extends Fragment {

    private RecipeViewModel recipeViewModel;
    private IngredientViewModel ingredientViewModel;
    private Recipe currentRecipe;
    private ImageView recipeImageView;
    private EditText recipeDescriptionEditText;
    private RecipeIngredientsAdapter ingredientAdapter;
    private Button addIngredientButton;
    private boolean waitingForQRScan = false;
    private static final String PEXELS_API_URL = "https://api.pexels.com/v1/search";
    private static final String PEXELS_API_KEY = "j4SkVZUtpRzR1xNUXf6yNgr8VhFsmzsEGtxOy8a2BJ6M8W0d8nkOsQj8";
    private String nextPageUrl; // for "infinite" scrolling
    private static final int IMAGE_GRID_COLUMNS = 3;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        recipeViewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
        ingredientViewModel = new ViewModelProvider(requireActivity()).get(IngredientViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recipe_details, container, false);
        EditText recipeNameEditText = view.findViewById(R.id.recipe_name_text_view);
        recipeImageView = view.findViewById(R.id.recipe_image_view);
        recipeDescriptionEditText = view.findViewById(R.id.recipe_description_edit_text);
        Button deleteButton = view.findViewById(R.id.button_delete);
        addIngredientButton = view.findViewById(R.id.add_ingredient_button);

        deleteButton.setOnClickListener(v -> deleteRecipe());

        recipeImageView.setOnClickListener(v -> showImageSourceDialog());

        if (getArguments() != null) {
            int recipeId = getArguments().getInt("recipeId");

            // Observe recipe
            recipeViewModel.getRecipeById(recipeId).observe(getViewLifecycleOwner(), recipe -> {
                if (recipe != null) {
                    currentRecipe = recipe;
                    if (!recipeNameEditText.getText().toString().equals(recipe.getName())) {
                        recipeNameEditText.setText(recipe.getName());
                    }
                    if (!recipeDescriptionEditText.getText().toString().equals(recipe.getDescription())) {
                        recipeDescriptionEditText.setText(recipe.getDescription());
                    }
                    if (recipe.getImagePath() != null && !recipe.getImagePath().isEmpty()) {
                        Glide.with(requireContext())
                                .load(recipe.getImagePath())
                                .into(recipeImageView);
                    }
                }
            });

            // Observe ingredients for this recipe
            ingredientViewModel.getIngredientsForRecipe(recipeId).observe(getViewLifecycleOwner(), recipeIngredientsWithIngredient -> {
                if (recipeIngredientsWithIngredient != null) {
                    ingredientAdapter.setRecipeIngredientsWithIngredient(recipeIngredientsWithIngredient);
                }
            });
        }

        // Text change listeners
        recipeNameEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (currentRecipe != null && !s.toString().equals(currentRecipe.getName())) {
                    currentRecipe.setName(s.toString());
                    recipeViewModel.update(currentRecipe);
                }
            }
        });

        recipeDescriptionEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (currentRecipe != null && !s.toString().equals(currentRecipe.getDescription())) {
                    currentRecipe.setDescription(s.toString());
                    recipeViewModel.update(currentRecipe);
                }
            }
        });

        return view;
    }

    private void onImageSelected(String imageUri, AlertDialog dialog) {
        if (currentRecipe != null) {
            currentRecipe.setImagePath(imageUri);
            recipeViewModel.update(currentRecipe);
        }
        Glide.with(requireContext()).load(imageUri).into(recipeImageView);
        dialog.dismiss();
    }

    private void onlineImagePicker() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_online_image_picker, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        EditText searchEditText = dialogView.findViewById(R.id.search_edit_text);
        Button goButton = dialogView.findViewById(R.id.go_button);
        RecyclerView recyclerView = dialogView.findViewById(R.id.image_grid_view);

        ArrayList<String> imageUrls = new ArrayList<>();
        OnlineImageAdapter onlineImageAdapter = new OnlineImageAdapter(getContext(), imageUrls, imageUrl -> onImageSelected(imageUrl, dialog));
        recyclerView.setAdapter(onlineImageAdapter);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), IMAGE_GRID_COLUMNS));

        goButton.setOnClickListener(v -> {
            String query = searchEditText.getText().toString();
            if (!query.isEmpty()) {
                imageUrls.clear();
                onlineImageAdapter.notifyDataSetChanged();
                String url = PEXELS_API_URL + "?query=" + query;
                fetchImages(url, imageUrls, onlineImageAdapter);
            }
        });

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (!recyclerView.canScrollVertically(1) && nextPageUrl != null) { // if at the end of vertical scroll
                    fetchImages(nextPageUrl, imageUrls, onlineImageAdapter);
                }
            }
        });

        if (currentRecipe != null && currentRecipe.getName() != null && !currentRecipe.getName().isEmpty()) {
            searchEditText.setText(currentRecipe.getName());
            goButton.performClick();
        }

        dialog.show();
    }

    private void fetchImages(String url, ArrayList<String> imageUrls, OnlineImageAdapter onlineImageAdapter) {
        RequestQueue queue = Volley.newRequestQueue(requireContext());
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray photos = response.getJSONArray("photos");
                        int currentSize = imageUrls.size();
                        for (int i = 0; i < photos.length(); i++) {
                            JSONObject photo = photos.getJSONObject(i);
                            JSONObject src = photo.getJSONObject("src");
                            imageUrls.add(src.getString("medium"));
                        }
                        onlineImageAdapter.notifyItemRangeInserted(currentSize, photos.length());
                        nextPageUrl = response.has("next_page") ? response.getString("next_page") : null;

                    } catch (JSONException e) {
                        Log.e("RecipeDetailsFragment", "Error parsing JSON", e);
                    }
                },
                error -> {
                    Log.e("RecipeDetailsFragment", "Error fetching images", error);
                    if (getContext() != null) {
                        String errorMessage = "Error fetching images";
                        if (error.networkResponse != null) {
                            errorMessage += ": Error " + error.networkResponse.statusCode;
                        }
                        Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("Authorization", PEXELS_API_KEY);
                return params;
            }
        };

        queue.add(jsonObjectRequest);
    }


    private void localImagePicker() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_image_grid, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        RecyclerView recyclerView = dialogView.findViewById(R.id.image_grid_view);
        ImageAdapter imageAdapter = new ImageAdapter(getContext(), imageUri -> onImageSelected(imageUri, dialog));
        recyclerView.setAdapter(imageAdapter);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), IMAGE_GRID_COLUMNS));

        dialog.show();
    }

    private void deleteRecipe() {
        if (currentRecipe != null) {
            new AlertDialog.Builder(getContext())
                    .setTitle("Delete Recipe")
                    .setMessage("Are you sure you want to delete this recipe?")
                    .setPositiveButton("DELETE", (dialog, which) -> {
                        recipeViewModel.delete(currentRecipe);
                        NavHostFragment.findNavController(this).popBackStack();
                    })
                    .setNegativeButton("CANCEL", null)
                    .show();
        }
    }

    private void showImageSourceDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("Choose Image Source")
                .setItems(new CharSequence[]{"Local Images", "Online Images"}, (dialog, which) -> {
                    if (which == 0) {
                        localImagePicker();
                    } else {
                        onlineImagePicker();
                    }
                })
                .show();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Setup ingredients RecyclerView
        RecyclerView ingredientsRecyclerView = view.findViewById(R.id.ingredients_recycler_view);
        ingredientsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        ingredientAdapter = new RecipeIngredientsAdapter();
        ingredientsRecyclerView.setAdapter(ingredientAdapter);

        ingredientsRecyclerView.setItemAnimator(null);

        // Set up adapter listeners
        ingredientAdapter.setOnIngredientQuantityChangeListener((recipeIngredient, newQuantity) -> {
            // Update quantity in database
            ingredientViewModel.updateRecipeIngredient(recipeIngredient);
        });

        ingredientAdapter.setOnIngredientDeleteListener((recipeIngredient, position) -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Delete Ingredient")
                    .setMessage("Remove " + recipeIngredient.getIngredient().getName() + " from recipe?")
                    .setPositiveButton("DELETE", (dialog, which) -> {
                        ingredientViewModel.removeIngredientFromRecipe(recipeIngredient);

                        Toast.makeText(requireContext(), "Ingredient removed", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("CANCEL", null)
                    .show();
        });

        // Add ingredient button
        addIngredientButton.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Add Ingredient")
                    .setMessage("Choose how to add ingredient:")
                    .setPositiveButton("Scan QR Code", (dialog, which) -> {
                        waitingForQRScan = true;
                        NavHostFragment.findNavController(this)
                                .navigate(R.id.action_recipeDetailsFragment_to_qrScannerFragment);
                    })
                    .setNegativeButton("Select from List", (dialog, which) -> {
                        showSelectIngredientDialog();
                    })
                    .setNeutralButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public void onResume() {
        super.onResume();

        // Check if returning from QR scanner
        if (waitingForQRScan) {
            waitingForQRScan = false;

            // Get scanned QR code
            String qrCode = ingredientViewModel.getScannedQrCode().getValue();

            if (qrCode != null && !qrCode.isEmpty()) {
                handleScannedQRCode(qrCode);
                ingredientViewModel.clearScannedQrCode();
            }
        }
    }

    /**
     * Handle scanned QR code
     */
    private void handleScannedQRCode(String qrCode) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                Ingredient ingredient = ingredientViewModel.getIngredientByQrCode(qrCode).get();

                requireActivity().runOnUiThread(() -> {
                    if (ingredient != null) {
                        // Ingredient exists
                        showQuantityDialogAndAdd(ingredient);
                    } else {
                        // Ingredient doesn't exist
                        showCreateIngredientDialog(qrCode);
                    }
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(),
                                "Error checking ingredient: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    /**
     * Show dialog to create new ingredient from scanned QR
     */
    private void showCreateIngredientDialog(String qrCode) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_ingredient, null);
        EditText etName = dialogView.findViewById(R.id.et_ingredient_name);
        EditText etQrCode = dialogView.findViewById(R.id.et_qr_code);

        // Pre-fill QR code
        etQrCode.setText(qrCode);
        etQrCode.setEnabled(false);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("New Ingredient Scanned")
                .setMessage("This ingredient doesn't exist. Create it?")
                .setView(dialogView)
                .setPositiveButton("Create & Add", null)
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }

            // Create ingredient
            Ingredient newIngredient = new Ingredient(qrCode, name);

            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.execute(() -> {
                try {
                    Long ingredientId = ingredientViewModel.insertIngredient(newIngredient).get();
                    newIngredient.setId(ingredientId.intValue());

                    requireActivity().runOnUiThread(() -> {
                        dialog.dismiss();
                        Toast.makeText(requireContext(), "Ingredient created!", Toast.LENGTH_SHORT).show();
                        showQuantityDialogAndAdd(newIngredient);
                    });
                } catch (Exception e) {
                    requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(),
                                    "Error creating ingredient: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show()
                    );
                }
            });
        });
    }

    /**
     * Show dialog to select ingredient from existing list
     */
    private void showSelectIngredientDialog() {
        ingredientViewModel.getAllIngredients().observe(getViewLifecycleOwner(), allIngredients -> {
            if (allIngredients == null || allIngredients.isEmpty()) {
                Toast.makeText(requireContext(),
                        "No ingredients available. Scan QR code to add new ingredients.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            String[] ingredientNames = new String[allIngredients.size()];
            for (int i = 0; i < allIngredients.size(); i++) {
                ingredientNames[i] = allIngredients.get(i).getName();
            }

            new AlertDialog.Builder(requireContext())
                    .setTitle("Select Ingredient")
                    .setItems(ingredientNames, (dialog, which) -> {
                        Ingredient selectedIngredient = allIngredients.get(which);
                        showQuantityDialogAndAdd(selectedIngredient);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void showQuantityDialogAndAdd(Ingredient ingredient) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_ingredient_to_recipe, null);
        EditText etQuantity = dialogView.findViewById(R.id.et_quantity);
        dialogView.findViewById(R.id.tv_ingredient_info).setVisibility(View.VISIBLE);
        ((android.widget.TextView)dialogView.findViewById(R.id.tv_ingredient_info))
                .setText("Adding: " + ingredient.getName());

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Set Quantity")
                .setView(dialogView)
                .setPositiveButton("Add", null)
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String quantityStr = etQuantity.getText().toString().trim();

            if (quantityStr.isEmpty()) {
                etQuantity.setError("Quantity is required");
                return;
            }

            try {
                int quantity = Integer.parseInt(quantityStr);
                if (quantity < 1 || quantity > 100) {
                    etQuantity.setError("Quantity must be between 1 and 100");
                    return;
                }

                // Check if already in recipe
                ExecutorService executor = Executors.newSingleThreadExecutor();
                executor.execute(() -> {
                    try {
                        Boolean exists = ingredientViewModel.isIngredientInRecipe(
                                currentRecipe.getId(),
                                ingredient.getId()
                        ).get();

                        requireActivity().runOnUiThread(() -> {
                            if (Boolean.TRUE.equals(exists)) {
                                Toast.makeText(requireContext(),
                                        "Ingredient already in recipe!",
                                        Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                            } else {
                                // Add to recipe
                                RecipeIngredient recipeIngredient = new RecipeIngredient(
                                        currentRecipe.getId(),
                                        ingredient.getId(),
                                        quantity
                                );

                                ingredientViewModel.addIngredientToRecipe(recipeIngredient);
                                Toast.makeText(requireContext(), "Ingredient added!", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                            }
                        });
                    } catch (Exception e) {
                        requireActivity().runOnUiThread(() ->
                                Toast.makeText(requireContext(),
                                        "Error: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show()
                        );
                    }
                });

            } catch (NumberFormatException e) {
                etQuantity.setError("Please enter a valid number");
            }
        });
    }
}