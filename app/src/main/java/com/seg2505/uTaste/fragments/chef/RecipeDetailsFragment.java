package com.seg2505.uTaste.fragments.chef;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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

import com.bumptech.glide.Glide;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.Ingredient;
import com.seg2505.uTaste.data.IngredientViewModel;
import com.seg2505.uTaste.data.Recipe;
import com.seg2505.uTaste.data.RecipeIngredient;
import com.seg2505.uTaste.data.RecipeIngredientWithIngredient;
import com.seg2505.uTaste.fragments.chef.adapters.ImageAdapter;
import com.seg2505.uTaste.fragments.chef.adapters.RecipeIngredientsAdapter;

import java.util.ArrayList;
import java.util.List;

public class RecipeDetailsFragment extends Fragment {

    private RecipeViewModel recipeViewModel;
    private IngredientViewModel ingredientViewModel;
    private Recipe currentRecipe;
    private ImageView recipeImageView;
    private EditText recipeDescriptionEditText;
    private RecipeIngredientsAdapter ingredientAdapter;
    private Button addIngredientButton;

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

        deleteButton.setOnClickListener(v -> {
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
        });
        //TODO maybe i can refactor this?
        recipeImageView.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_image_grid, null);
            builder.setView(dialogView);
            AlertDialog dialog = builder.create();

            RecyclerView recyclerView = dialogView.findViewById(R.id.image_grid_view);
            ImageAdapter imageAdapter = new ImageAdapter(getContext(), imageUri -> {
                if (currentRecipe != null) {
                    currentRecipe.setImagePath(imageUri);
                    recipeViewModel.update(currentRecipe);
                }
                Glide.with(requireContext())
                        .load(imageUri)
                        .into(recipeImageView);
                dialog.dismiss();
            });
            recyclerView.setAdapter(imageAdapter);
            recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3, GridLayoutManager.HORIZONTAL, false));

            dialog.show();
        });
        if (getArguments() != null) {
            int recipeId = getArguments().getInt("recipeId");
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

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RecyclerView ingredientsRecyclerView = view.findViewById(R.id.ingredients_recycler_view);
        ingredientsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        ingredientAdapter = new RecipeIngredientsAdapter();
        ingredientsRecyclerView.setAdapter(ingredientAdapter);


        ingredientAdapter.setOnIngredientQuantityChangeListener((recipeIngredient, newQuantity) -> {
            // Update quantity in database
            ingredientViewModel.updateRecipeIngredient(recipeIngredient);
            Toast.makeText(requireContext(), "Quantity updated", Toast.LENGTH_SHORT).show();
        });

        ingredientAdapter.setOnIngredientDeleteListener((recipeIngredient, position) -> {
            // Delete ingredient from recipe with confirmation
            new AlertDialog.Builder(requireContext())
                    .setTitle("Remove Ingredient")
                    .setMessage("Remove this ingredient from the recipe?")
                    .setPositiveButton("REMOVE", (dialog, which) -> {
                        ingredientViewModel.removeIngredientFromRecipe(recipeIngredient);
                        Toast.makeText(requireContext(), "Ingredient removed", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("CANCEL", null)
                    .show();
        });

        addIngredientButton.setOnClickListener(v -> {
            if (currentRecipe != null) {
                showAddIngredientDialog();
            }
        });
    }


    private void showAddIngredientDialog() {

        ingredientViewModel.getAllIngredients().observe(getViewLifecycleOwner(), allIngredients -> {
            if (allIngredients == null || allIngredients.isEmpty()) {
                Toast.makeText(requireContext(),
                        "No ingredients available. Please add ingredients first.",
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
                        showQuantityInputDialog(selectedIngredient);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void showQuantityInputDialog(Ingredient ingredient) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_ingredient, null);
        EditText etQuantity = dialogView.findViewById(R.id.et_ingredient_name);
        etQuantity.setHint("Quantity (%)");

        dialogView.findViewById(R.id.et_qr_code).setVisibility(View.GONE);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Add " + ingredient.getName())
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
                if (quantity < 0 || quantity > 100) {
                    etQuantity.setError("Quantity must be between 0 and 100");
                    return;
                }

                // Add ingredient to recipe
                RecipeIngredient recipeIngredient = new RecipeIngredient(
                        currentRecipe.getId(),
                        ingredient.getId(),
                        quantityStr
                );

                ingredientViewModel.addIngredientToRecipe(recipeIngredient);
                Toast.makeText(requireContext(), "Ingredient added!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();

            } catch (NumberFormatException e) {
                etQuantity.setError("Please enter a valid number");
            }
        });
    }
}