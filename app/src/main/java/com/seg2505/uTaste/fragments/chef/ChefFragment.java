package com.seg2505.uTaste.fragments.chef;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.IngredientViewModel;
import com.seg2505.uTaste.databinding.FragmentChefHomeBinding;
import com.seg2505.uTaste.data.UserViewModel;

/**
 * A fragment representing the Chef home screen.
 * Updated to include navigation to IngredientsListFragment.
 */
public class ChefFragment extends Fragment {

    private UserViewModel userViewModel;
    private RecipeViewModel recipeViewModel;
    private FragmentChefHomeBinding binding;

    private IngredientViewModel ingredientViewModel;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        recipeViewModel = new ViewModelProvider(requireActivity()).get(RecipeViewModel.class);
        ingredientViewModel = new ViewModelProvider(requireActivity()).get(IngredientViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_chef_home, container, false);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setUserVm(userViewModel);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // My Recipes
        binding.cardRecipes.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_chefFragment_to_RecipesListFragment)
        );

        // Add Recipe
        binding.cardAddRecipe.setOnClickListener(v -> {
            recipeViewModel.fireDoCreateNewRecipeAction(); // trigger the creation with the view model
            NavHostFragment.findNavController(this).navigate(R.id.action_chefFragment_to_RecipesListFragment);
        });

        // Ingredients
        binding.cardIngredients.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_chefFragment_to_ingredientsListFragment)
        );

        // Nutrition
        binding.cardAddIngredient.setOnClickListener(v -> {
            ingredientViewModel.fireDoCreateNewIngredientAction();
            NavHostFragment.findNavController(this).navigate(R.id.action_chefFragment_to_ingredientsListFragment);
        });
    }
}