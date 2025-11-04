package com.seg2505.uTaste.fragments.chef;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.IngredientViewModel;
import com.seg2505.uTaste.data.Recipe;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RecipesListFragment extends Fragment {

    private RecipeViewModel recipeViewModel;
    private RecipeAdapter recipeAdapter;
    private RecyclerView recyclerView;
    private IngredientViewModel ingredientViewModel;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recipes, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_recipes);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        ingredientViewModel = new ViewModelProvider(requireActivity()).get(IngredientViewModel.class);

        recipeAdapter = new RecipeAdapter(getContext(), ingredientViewModel, getViewLifecycleOwner());
        recyclerView.setAdapter(recipeAdapter);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recipeViewModel = new ViewModelProvider(requireActivity()).get(RecipeViewModel.class);

        recipeViewModel.getAllRecipes().observe(getViewLifecycleOwner(), recipes -> {

            if (recipes == null || recipes.isEmpty()) {
                addTestRecipes();
            }

            recipeAdapter.submitList(recipes);
        });

        // this is fine since we sort by last modified but if we were to change the sorting this would need to change
        recipeAdapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                if (positionStart == 0) {
                    recyclerView.scrollToPosition(0);
                }
            }
        });

        recipeViewModel.getDoCreateNewRecipeAction().observe(getViewLifecycleOwner(), doCreate -> {
            if (doCreate) {
                createNewRecipe();
                recipeViewModel.consumeDoCreateNewRecipeAction();
            }
        });

        FloatingActionButton fabAddRecipe = view.findViewById(R.id.fab_create_recipe);
        fabAddRecipe.setOnClickListener(v -> createNewRecipe());
    }

    private void createNewRecipe(){
        Recipe r = new Recipe("Recipe Name", "Recipe Description",  "");
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        // TODO: not sure about this (is this the proper way)
        executor.execute(() -> {
            try {
                long recipeId = recipeViewModel.insert(r).get();
                handler.post(() -> {
                    Bundle bundle = new Bundle();
                    bundle.putInt("recipeId", (int) recipeId);
                    Navigation.findNavController(requireView()).navigate(R.id.action_RecipesListFragment_to_recipeDetailsFragment, bundle);
                });
            } catch (Exception e) {
                //TODO
            }
        });
    }

    private void addTestRecipes() { // TODO this is just for testing.
        recipeViewModel.insert(new Recipe("Famous Pancake Stack", "A towering stack of fluffy, golden pancakes drizzled with maple syrup and a hint of vanilla, perfect for a comforting breakfast.",  "file:///android_asset/RecipeLocalImages/sam-moghadam-yxZSAjyToP4-unsplash.jpg"));
        recipeViewModel.insert(new Recipe("Potato & Herbs", "Crispy roasted potatoes tossed with fresh herbs, garlic, and olive oil for a simple yet flavorful side dish.",  "file:///android_asset/RecipeLocalImages/Chicken-Sweet-Potato-Meal-Prep-Bowls-Recipe.jpg"));
        recipeViewModel.insert(new Recipe("Chocolate Cake", "Rich, moist chocolate cake layered with creamy chocolate frosting, a chocolate lover’s ultimate indulgence.", "file:///android_asset/RecipeLocalImages/jacob-thomas-6jHpcBPw7i8-unsplash.jpg"));
    }
}
