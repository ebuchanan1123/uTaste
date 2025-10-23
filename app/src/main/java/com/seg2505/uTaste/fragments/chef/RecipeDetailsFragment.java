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
import com.seg2505.uTaste.data.Recipe;
import com.seg2505.uTaste.data.RecipeIngredient;
import com.seg2505.uTaste.fragments.chef.adapters.ImageAdapter;
import com.seg2505.uTaste.fragments.chef.adapters.RecipeIngredientsAdapter;

import java.util.ArrayList;
import java.util.List;

public class RecipeDetailsFragment extends Fragment {

    private RecipeViewModel recipeViewModel;
    private Recipe currentRecipe;
    private ImageView recipeImageView;
    private EditText recipeDescriptionEditText;
    private RecipeIngredientsAdapter ingredientAdapter;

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
            });
        }

        recipeNameEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (currentRecipe != null && !s.toString().equals(currentRecipe.getName())) {
                    currentRecipe.setName(s.toString());
                    recipeViewModel.update(currentRecipe);
                }
            }
        });

        recipeDescriptionEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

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
    }
}
