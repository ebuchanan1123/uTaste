package com.seg2505.uTaste.fragments.chef;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.models.Recipe;

import java.util.ArrayList;

public class RecipesFragment extends Fragment {

    private RecyclerView recyclerView;
    private RecipeAdapter recipeAdapter;
    private ArrayList<Recipe> recipes;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recipes, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_recipes);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        recipes = new ArrayList<>();
        // test data
        recipes.add(new Recipe("Spaghetti Bolognese", "A classic Italian dish.", "Ingredients: ...", R.drawable.chicken));
        recipes.add(new Recipe("Chicken Curry", "A flavorful and spicy curry.", "Ingredients: ...", R.drawable.chicken));
        recipes.add(new Recipe("Chocolate Cake", "A decadent dessert.", "Ingredients: ...", R.drawable.chicken));


        recipeAdapter = new RecipeAdapter(getContext(), recipes);
        recyclerView.setAdapter(recipeAdapter);

        return view;
    }
}
