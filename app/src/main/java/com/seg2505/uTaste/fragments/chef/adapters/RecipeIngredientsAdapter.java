package com.seg2505.uTaste.fragments.chef.adapters;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.NumberPicker;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.RecipeIngredient;

import java.util.ArrayList;
import java.util.List;

public class RecipeIngredientsAdapter extends RecyclerView.Adapter<RecipeIngredientsAdapter.RecipeIngredientViewHolder> {

    private List<RecipeIngredient> recipeIngredients = new ArrayList<>();

    @NonNull
    @Override
    public RecipeIngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.ingredient_item, parent, false);
        return new RecipeIngredientViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeIngredientViewHolder holder, int position) {
        RecipeIngredient currentIngredient = recipeIngredients.get(position);
        holder.ingredientName.setText(currentIngredient.getIngredient().getName());

        try {
            int quantity = Integer.parseInt(currentIngredient.getQuantity());
            holder.ingredientQuantity.setValue(quantity);
        } catch (NumberFormatException e) {
            holder.ingredientQuantity.setValue(0);
        }

        holder.itemView.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle(currentIngredient.getIngredient().getName())
                    .setMessage("This is where specific ingredient info will be displayed.")
                    .setPositiveButton("OK", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return recipeIngredients.size();
    }

    public void setRecipeIngredients(List<RecipeIngredient> recipeIngredients) {
        this.recipeIngredients = recipeIngredients;
        notifyDataSetChanged(); // TODO look into this warning...
    }

    class RecipeIngredientViewHolder extends RecyclerView.ViewHolder {
        private final TextView ingredientName;
        private final NumberPicker ingredientQuantity;
        private final ImageButton deleteIngredient;

        public RecipeIngredientViewHolder(@NonNull View itemView) {
            super(itemView);
            ingredientName = itemView.findViewById(R.id.ingredient_name);
            ingredientQuantity = itemView.findViewById(R.id.ingredient_quantity);
            deleteIngredient = itemView.findViewById(R.id.delete_ingredient);

            ingredientQuantity.setMinValue(0);
            ingredientQuantity.setMaxValue(100);
            ingredientQuantity.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
        }
    }
}
