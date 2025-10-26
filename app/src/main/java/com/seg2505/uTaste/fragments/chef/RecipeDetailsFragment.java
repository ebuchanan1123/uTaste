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

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.Ingredient;
import com.seg2505.uTaste.data.Recipe;
import com.seg2505.uTaste.data.RecipeIngredient;
import com.seg2505.uTaste.fragments.chef.adapters.ImageAdapter;
import com.seg2505.uTaste.fragments.chef.adapters.OnlineImageAdapter;
import com.seg2505.uTaste.fragments.chef.adapters.RecipeIngredientsAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecipeDetailsFragment extends Fragment {

    private RecipeViewModel recipeViewModel;
    private Recipe currentRecipe;
    private ImageView recipeImageView;
    private EditText recipeDescriptionEditText;
    private RecipeIngredientsAdapter ingredientAdapter;
    private static final String PEXELS_API_URL = "https://api.pexels.com/v1/search";
    private static final String PEXELS_API_KEY = "j4SkVZUtpRzR1xNUXf6yNgr8VhFsmzsEGtxOy8a2BJ6M8W0d8nkOsQj8";
    private String nextPageUrl; // for "infinite" scrolling
    private static final int IMAGE_GRID_COLUMNS = 3;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        recipeViewModel = new ViewModelProvider(this).get(RecipeViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recipe_details, container, false);
        EditText recipeNameEditText = view.findViewById(R.id.recipe_name_text_view);
        recipeImageView = view.findViewById(R.id.recipe_image_view);
        recipeDescriptionEditText = view.findViewById(R.id.recipe_description_edit_text);
        Button deleteButton = view.findViewById(R.id.button_delete);

        deleteButton.setOnClickListener(v -> deleteRecipe());

        recipeImageView.setOnClickListener(v -> showImageSourceDialog());

        if (getArguments() != null) {
            int recipeId = getArguments().getInt("recipeId");
            recipeViewModel.getRecipeById(recipeId).observe(getViewLifecycleOwner(), this::updateUiWithRecipe);
        }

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

    private void updateUiWithRecipe(Recipe recipe) {
        if (recipe == null) return;
        currentRecipe = recipe;
        EditText recipeNameEditText = requireView().findViewById(R.id.recipe_name_text_view);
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

        //TODO this is just dummy data for testing
        List<RecipeIngredient> dummyIngredients = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Ingredient ingredient = new Ingredient("Dummy Ingredient " + i);
            RecipeIngredient recipeIngredient = new RecipeIngredient(recipe.getId(), i, String.valueOf(i * 10)); // e.g., 10, 20, 30...
            recipeIngredient.setIngredient(ingredient);
            dummyIngredients.add(recipeIngredient);
        }
        ingredientAdapter.setRecipeIngredients(dummyIngredients);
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

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView ingredientsRecyclerView = view.findViewById(R.id.ingredients_recycler_view);
        ingredientsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        ingredientAdapter = new RecipeIngredientsAdapter();
        ingredientsRecyclerView.setAdapter(ingredientAdapter);
    }
}
