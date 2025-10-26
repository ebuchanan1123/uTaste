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
import com.seg2505.uTaste.data.RecipeIngredientWithIngredient;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying recipe ingredients in RecipeDetailsFragment.
 * Updated to work with real database data instead of dummy data.
 */
public class RecipeIngredientsAdapter extends RecyclerView.Adapter<RecipeIngredientsAdapter.RecipeIngredientViewHolder> {

    private List<RecipeIngredient> recipeIngredients = new ArrayList<>();
    private OnIngredientQuantityChangeListener quantityChangeListener;
    private OnIngredientDeleteListener deleteListener;

    @NonNull
    @Override
    public RecipeIngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.ingredient_item, parent, false);
        return new RecipeIngredientViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeIngredientViewHolder holder, int position) {
        RecipeIngredient currentIngredient = recipeIngredients.get(position);

        // Set ingredient name
        if (currentIngredient.getIngredient() != null) {
            holder.ingredientName.setText(currentIngredient.getIngredient().getName());
        } else {
            holder.ingredientName.setText("Unknown Ingredient");
        }

        // Set quantity in NumberPicker
        try {
            int quantity = Integer.parseInt(currentIngredient.getQuantity());
            holder.ingredientQuantity.setValue(quantity);
        } catch (NumberFormatException e) {
            holder.ingredientQuantity.setValue(0);
        }

        // Quantity change listener
        holder.ingredientQuantity.setOnValueChangedListener((picker, oldVal, newVal) -> {
            if (quantityChangeListener != null) {
                currentIngredient.setQuantity(String.valueOf(newVal));
                quantityChangeListener.onQuantityChange(currentIngredient, newVal);
            }
        });

        // Delete button listener
        holder.deleteIngredient.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onIngredientDelete(currentIngredient, position);
            }
        });

        // Click on item to show ingredient details
        holder.itemView.setOnClickListener(v -> {
            if (currentIngredient.getIngredient() != null) {
                showIngredientInfoDialog(v, currentIngredient);
            }
        });
    }

    @Override
    public int getItemCount() {
        return recipeIngredients.size();
    }

    /**
     * Update the list of recipe ingredients
     * @param recipeIngredients New list of recipe ingredients
     */
    public void setRecipeIngredients(List<RecipeIngredient> recipeIngredients) {
        this.recipeIngredients = recipeIngredients;
        notifyDataSetChanged();
    }

    /**
     * Update the list from RecipeIngredientWithIngredient objects
     * @param recipeIngredientsWithIngredient List from database query
     */
    public void setRecipeIngredientsWithIngredient(List<RecipeIngredientWithIngredient> recipeIngredientsWithIngredient) {
        this.recipeIngredients.clear();
        for (RecipeIngredientWithIngredient item : recipeIngredientsWithIngredient) {
            this.recipeIngredients.add(item.toRecipeIngredient());
        }
        notifyDataSetChanged();
    }

    /**
     * Show dialog with ingredient information
     */
    private void showIngredientInfoDialog(View view, RecipeIngredient recipeIngredient) {
        String ingredientName = recipeIngredient.getIngredient().getName();
        String qrCode = recipeIngredient.getIngredient().getQrCodeId();
        String message = "QR Code: " + (qrCode != null ? qrCode : "N/A") + "\n" +
                "Quantity: " + recipeIngredient.getQuantity() + "%";

        new AlertDialog.Builder(view.getContext())
                .setTitle(ingredientName)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    /**
     * Set listener for quantity changes
     */
    public void setOnIngredientQuantityChangeListener(OnIngredientQuantityChangeListener listener) {
        this.quantityChangeListener = listener;
    }

    /**
     * Set listener for ingredient deletion
     */
    public void setOnIngredientDeleteListener(OnIngredientDeleteListener listener) {
        this.deleteListener = listener;
    }

    // ViewHolder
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

    // Listener interfaces
    public interface OnIngredientQuantityChangeListener {
        void onQuantityChange(RecipeIngredient recipeIngredient, int newQuantity);
    }

    public interface OnIngredientDeleteListener {
        void onIngredientDelete(RecipeIngredient recipeIngredient, int position);
    }
}
