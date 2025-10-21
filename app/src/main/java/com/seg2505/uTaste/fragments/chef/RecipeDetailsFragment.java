package com.seg2505.uTaste.fragments.chef;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.Recipe;
// TODO finish this class
public class RecipeDetailsFragment extends Fragment {

    private RecipeViewModel recipeViewModel;
    private Recipe currentRecipe;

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

        if (getArguments() != null) {
            int recipeId = getArguments().getInt("recipeId");
            recipeViewModel.getRecipeById(recipeId).observe(getViewLifecycleOwner(), recipe -> {
                if (recipe != null) {
                    currentRecipe = recipe;
                    if (!recipeNameEditText.getText().toString().equals(recipe.getName())) {
                        recipeNameEditText.setText(recipe.getName());
                    }
                }
            });
        }

        recipeNameEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (currentRecipe != null && !s.toString().equals(currentRecipe.getName())) {
                    currentRecipe.setName(s.toString());
                    recipeViewModel.update(currentRecipe);
                }
            }
        });

        return view;
    }
}
