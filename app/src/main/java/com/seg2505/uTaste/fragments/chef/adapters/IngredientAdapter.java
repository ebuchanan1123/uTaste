package com.seg2505.uTaste.fragments.chef.adapters;

import static com.seg2505.uTaste.utils.MiscUtils.formatDate;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.Ingredient;

import java.util.List;
import java.util.Objects;

/**
 * Adapter for displaying a list of ingredients in a RecyclerView.
 * Provides edit and delete functionality for each ingredient.
 * Follows the same pattern as RecipeAdapter.
 */
public class IngredientAdapter extends ListAdapter<Ingredient, IngredientAdapter.IngredientViewHolder> {

    private final Context context;
    private OnIngredientClickListener clickListener;
    private OnIngredientDeleteListener deleteListener;
    private OnIngredientEditListener editListener;
    // Keep a reference to the RecyclerView when attached so the adapter can
    // perform scrolling when the list changes.
    private RecyclerView recyclerView;

    public IngredientAdapter(Context context) {
        super(DIFF_CALLBACK);
        this.context = context;
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        this.recyclerView = recyclerView;
    }

    @Override
    public void onDetachedFromRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onDetachedFromRecyclerView(recyclerView);
        this.recyclerView = null;
    }

    @Override
    public void onCurrentListChanged(@NonNull List<Ingredient> previousList, @NonNull List<Ingredient> currentList) {
        super.onCurrentListChanged(previousList, currentList);

        // Used to scroll to the most recent item in the list.

        // no idea if theres a more efficient way but it works well
        int latestIndex = -1;
        long latestTime = Long.MIN_VALUE;
        for (int i = 0; i < currentList.size(); i++) {
            Ingredient it = currentList.get(i);
            long time = 0L;
            if (it.getLastModified() != null) {
                time = it.getLastModified().getTime();
            } else if (it.getCreatedAt() != null) {
                time = it.getCreatedAt().getTime();
            }
            if (time > latestTime) {
                latestTime = time;
                latestIndex = i;
            }
        }

        if (latestIndex >= 0 && recyclerView != null) {
            // Use immediate scroll to avoid UI jump artifacts during diffing.
            recyclerView.scrollToPosition(latestIndex);
        }
    }

    // DiffUtil for efficient RecyclerView updates
    private static final DiffUtil.ItemCallback<Ingredient> DIFF_CALLBACK = new DiffUtil.ItemCallback<Ingredient>() {
        @Override
        public boolean areItemsTheSame(@NonNull Ingredient oldItem, @NonNull Ingredient newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Ingredient oldItem, @NonNull Ingredient newItem) {
            Log.d("IngredientAdapter", "areContentsTheSame: \n\toldItem=" + oldItem + "\n\tnewItem=" + newItem);
            return Objects.equals(oldItem.getName(), newItem.getName()) &&
                   Objects.equals(oldItem.getBarcodeId(), newItem.getBarcodeId()) &&
                   Objects.equals(oldItem.getLastModified(), newItem.getLastModified());
        }
    };

    @NonNull
    @Override
    public IngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ingredient_list, parent, false);
        return new IngredientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IngredientViewHolder holder, int position) {
        Ingredient ingredient = getItem(position);

        holder.ingredientName.setText(ingredient.getName());
        holder.barcodeId.setText(ingredient.getBarcodeId() != null ?
                "Bar: " + ingredient.getBarcodeId() : "No Bar Code");
        holder.createdAt.setText("Added: " + formatDate(ingredient.getCreatedAt()));
        holder.lastModified.setText("Modified: " + formatDate(ingredient.getLastModified()));

        // Click listeners
        holder.cardView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onIngredientClick(ingredient);
            }
        });

        holder.editButton.setOnClickListener(v -> {
            if (editListener != null) {
                editListener.onIngredientEdit(ingredient);
            }
        });

        holder.deleteButton.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onIngredientDelete(ingredient);
            }
        });
    }

    // Listeners
    public void setOnIngredientClickListener(OnIngredientClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnIngredientDeleteListener(OnIngredientDeleteListener listener) {
        this.deleteListener = listener;
    }

    public void setOnIngredientEditListener(OnIngredientEditListener listener) {
        this.editListener = listener;
    }

    // ViewHolder
    public static class IngredientViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView ingredientName;
        TextView barcodeId;
        TextView createdAt;
        TextView lastModified;
        ImageButton editButton;
        ImageButton deleteButton;

        public IngredientViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            ingredientName = itemView.findViewById(R.id.ingredient_name);
            barcodeId = itemView.findViewById(R.id.bar_code_id);
            createdAt = itemView.findViewById(R.id.tv_created_at);
            lastModified = itemView.findViewById(R.id.tv_last_modified);
            editButton = itemView.findViewById(R.id.button_edit);
            deleteButton = itemView.findViewById(R.id.button_delete);
        }
    }

    // Listener interfaces
    public interface OnIngredientClickListener {
        void onIngredientClick(Ingredient ingredient);
    }

    public interface OnIngredientDeleteListener {
        void onIngredientDelete(Ingredient ingredient);
    }

    public interface OnIngredientEditListener {
        void onIngredientEdit(Ingredient ingredient);
    }
}
