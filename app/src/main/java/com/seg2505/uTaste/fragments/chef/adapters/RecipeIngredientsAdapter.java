package com.seg2505.uTaste.fragments.chef.adapters;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.RecipeIngredient;
import com.seg2505.uTaste.data.RecipeIngredientWithIngredient;
import com.seg2505.uTaste.utils.MiscUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying recipe ingredients in RecipeDetailsFragment.
 */
public class RecipeIngredientsAdapter extends RecyclerView.Adapter<RecipeIngredientsAdapter.RecipeIngredientViewHolder> {

    private List<RecipeIngredient> recipeIngredients = new ArrayList<>();
    private OnIngredientQuantityChangeListener quantityChangeListener;
    private OnIngredientDeleteListener deleteListener;

    public RecipeIngredientsAdapter() {
        setHasStableIds(true);
    }

    @NonNull
    @Override
    public RecipeIngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.ingredient_item, parent, false);
        return new RecipeIngredientViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeIngredientViewHolder holder, @SuppressLint("RecyclerView") int position) {
        RecipeIngredient currentIngredient = recipeIngredients.get(position);

        // Set ingredient name
        if (currentIngredient.getIngredient() != null) {
            holder.ingredientName.setText(currentIngredient.getIngredient().getName());
        } else {
            holder.ingredientName.setText("Unknown Ingredient");
        }

        if (holder.textWatcher != null) {
            holder.ingredientQuantity.removeTextChangedListener(holder.textWatcher);
        }

        String currentText = holder.ingredientQuantity.getText().toString();
        String newText = String.valueOf(currentIngredient.getQuantity());
        if (!currentText.equals(newText)) {
            holder.ingredientQuantity.setText(newText);
        }

        holder.textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                // Get current position
                int currentPosition = holder.getBindingAdapterPosition();
                if (currentPosition == RecyclerView.NO_POSITION) return;

                RecipeIngredient ingredient = recipeIngredients.get(currentPosition);
                String newQuantityStr = s.toString().trim();

                // Validate quantity
                if (!newQuantityStr.isEmpty()) {
                    try {
                        int quantity = Integer.parseInt(newQuantityStr);
                        if (quantity >= 0 && quantity <= 100) {
                            // Only update if changed
                            if (ingredient.getQuantity() != quantity) {
                                ingredient.setQuantity(quantity);
                                if (quantityChangeListener != null) {
                                    quantityChangeListener.onQuantityChange(ingredient, quantity);
                                }
                            }
                        } else {
                            // Invalid range - show error but don't reset (let user finish typing)
                            holder.ingredientQuantity.setError("Must be 0-100");
                        }
                    } catch (NumberFormatException e) {
                        // Invalid number - will be handled when user finishes typing
                    }
                }
            }
        };

        // Add the new listener
        holder.ingredientQuantity.addTextChangedListener(holder.textWatcher);

        // Delete button listener
        holder.deleteIngredient.setOnClickListener(v -> {
            int currentPosition = holder.getBindingAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION && deleteListener != null) {
                deleteListener.onIngredientDelete(recipeIngredients.get(currentPosition), currentPosition);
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
    public void onViewRecycled(@NonNull RecipeIngredientViewHolder holder) {
        super.onViewRecycled(holder);
        // Clean up TextWatcher when view is recycled
        if (holder.textWatcher != null) {
            holder.ingredientQuantity.removeTextChangedListener(holder.textWatcher);
            holder.textWatcher = null;
        }
    }

    @Override
    public int getItemCount() {
        return recipeIngredients.size();
    }

    @Override
    public long getItemId(int position) {
        // Use the RecipeIngredient ID as stable ID
        return recipeIngredients.get(position).getId();
    }

    /**
     * Update the list of recipe ingredients using DiffUtil
     * This prevents notifyDataSetChanged() which causes focus loss
     * @param newRecipeIngredients New list of recipe ingredients
     */
    public void setRecipeIngredients(List<RecipeIngredient> newRecipeIngredients) {
        // Créer une référence finale pour la classe interne
        final List<RecipeIngredient> finalNewList = (newRecipeIngredients != null) ?
                newRecipeIngredients : new ArrayList<>();

        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return recipeIngredients.size();
            }

            @Override
            public int getNewListSize() {
                return newRecipeIngredients.size();
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                // Compare by ID
                return recipeIngredients.get(oldItemPosition).getId() == newRecipeIngredients.get(newItemPosition).getId();
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                RecipeIngredient oldItem = recipeIngredients.get(oldItemPosition);
                RecipeIngredient newItem = newRecipeIngredients.get(newItemPosition);

                // Compare quantity and ingredient name
                boolean sameQuantity = oldItem.getQuantity() == newItem.getQuantity();
                boolean sameName = oldItem.getIngredient() != null && newItem.getIngredient() != null &&
                        oldItem.getIngredient().getName().equals(newItem.getIngredient().getName());

                return sameQuantity && sameName;
            }
        });

        this.recipeIngredients.clear();
        this.recipeIngredients.addAll(newRecipeIngredients);
        diffResult.dispatchUpdatesTo(this);
    }

    /**
     * Update the list from RecipeIngredientWithIngredient objects
     * @param recipeIngredientsWithIngredient List from database query
     */
    public void setRecipeIngredientsWithIngredient(List<RecipeIngredientWithIngredient> recipeIngredientsWithIngredient) {
        List<RecipeIngredient> converted = new ArrayList<>();
        for (RecipeIngredientWithIngredient item : recipeIngredientsWithIngredient) {
            converted.add(item.toRecipeIngredient());
        }
        setRecipeIngredients(converted);
    }
    /**
     * Remove a specific ingredient at a position
     * Uses notifyItemRemoved for smooth animation without glitches
     * @param position Position of the ingredient to remove
     */
    public void removeIngredientAt(int position) {
        if (position >= 0 && position < recipeIngredients.size()) {
            recipeIngredients.remove(position);
            notifyItemRemoved(position);
        }
    }

    /**
     * Show dialog with ingredient information
     */
    private void showIngredientInfoDialog(View view, RecipeIngredient recipeIngredient) {
        String ingredientName = recipeIngredient.getIngredient().getName();
        String qrCode = recipeIngredient.getIngredient().getQrCodeId();
        String createdAt = MiscUtils.formatDate(recipeIngredient.getIngredient().getCreatedAt());
        String lastModified = MiscUtils.formatDate(recipeIngredient.getIngredient().getLastModified());

        String message = "QR Code: " + (qrCode != null ? qrCode : "N/A") + "\n" +
                "Quantity: " + recipeIngredient.getQuantity() + "%\n" +
                "Created: " + createdAt + "\n" +
                "Last Modified: " + lastModified;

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
    static class RecipeIngredientViewHolder extends RecyclerView.ViewHolder {
        private final TextView ingredientName;
        private final TextInputEditText ingredientQuantity;
        private final ImageButton deleteIngredient;
        private TextWatcher textWatcher;

        public RecipeIngredientViewHolder(@NonNull View itemView) {
            super(itemView);
            ingredientName = itemView.findViewById(R.id.ingredient_name);
            ingredientQuantity = itemView.findViewById(R.id.ingredient_quantity);
            deleteIngredient = itemView.findViewById(R.id.delete_ingredient);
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