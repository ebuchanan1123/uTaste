package com.seg2505.uTaste.fragments.waiter;

import static com.seg2505.uTaste.utils.MiscUtils.formatOrNA;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.IngredientViewModel;
import com.seg2505.uTaste.data.NutritionalCalculator;
import com.seg2505.uTaste.data.Recipe;
import com.seg2505.uTaste.fragments.chef.RecipeViewModel;

/**
 * Read-only recipe details for Waiter
 */
public class WaiterRecipeDetailsFragment extends Fragment {

    private RecipeViewModel recipeViewModel;
    private IngredientViewModel ingredientViewModel;

    private TextView recipeName;
    private TextView recipeDescription;
    private ImageView recipeImage;

    private TextView tvCal, tvFat, tvCarbs, tvProtein, tvFiber, tvSugar;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        recipeViewModel = new ViewModelProvider(requireActivity()).get(RecipeViewModel.class);
        ingredientViewModel = new ViewModelProvider(requireActivity()).get(IngredientViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_waiter_recipe_details, container, false);

        recipeName = view.findViewById(R.id.text_view_recipe_name);
        recipeDescription = view.findViewById(R.id.text_view_recipe_description);
        recipeImage = view.findViewById(R.id.recipe_image_view);

        tvCal = view.findViewById(R.id.tv_cal);
        tvFat = view.findViewById(R.id.tv_fat);
        tvCarbs = view.findViewById(R.id.tv_carbs);
        tvProtein = view.findViewById(R.id.tv_protein);
        tvFiber = view.findViewById(R.id.tv_fiber);
        tvSugar = view.findViewById(R.id.tv_sugar);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            int recipeId = getArguments().getInt("recipeId");

            recipeViewModel.getRecipeById(recipeId).observe(getViewLifecycleOwner(), recipe -> {
                if (recipe != null) {
                    displayRecipe(recipe);
                }
            });

            ingredientViewModel.getIngredientsForRecipe(recipeId).observe(getViewLifecycleOwner(), ingredients -> {
                if (ingredients != null && !ingredients.isEmpty()) {
                    NutritionalCalculator.NutritionalInfo info =
                            NutritionalCalculator.calculateTotals(ingredients);

                    tvCal.setText("Energy: " + formatOrNA(info.totalCalories, " Cal"));
                    tvFat.setText("Fat: " + formatOrNA(info.totalFat, " g"));
                    tvCarbs.setText("Carbs: " + formatOrNA(info.totalCarbohydrates, " g"));
                    tvProtein.setText("Protein: " + formatOrNA(info.totalProteins, " g"));
                    tvFiber.setText("Fiber: " + formatOrNA(info.totalFibers, " g"));
                    tvSugar.setText("Sugar: " + formatOrNA(info.totalSugar, " g"));
                } else {
                    // No ingredients
                    tvCal.setText("Energy: N/A");
                    tvFat.setText("Fat: N/A");
                    tvCarbs.setText("Carbs: N/A");
                    tvProtein.setText("Protein: N/A");
                    tvFiber.setText("Fiber: N/A");
                    tvSugar.setText("Sugar: N/A");
                }
            });
        }
    }

    private void displayRecipe(Recipe recipe) {
        recipeName.setText(recipe.getName());
        recipeDescription.setText(recipe.getDescription());

        if (recipe.getImagePath() != null && !recipe.getImagePath().isEmpty()) {
            Glide.with(requireContext())
                    .load(recipe.getImagePath())
                    .placeholder(R.drawable.page_not_found_svgrepo_com)
                    .into(recipeImage);
        }
    }
}