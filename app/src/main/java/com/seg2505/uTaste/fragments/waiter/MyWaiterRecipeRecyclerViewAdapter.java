package com.seg2505.uTaste.fragments.waiter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.seg2505.uTaste.data.Recipe;
import com.seg2505.uTaste.databinding.FragmentWaiterRecipeItemBinding;

import java.util.Objects;

public class MyWaiterRecipeRecyclerViewAdapter extends ListAdapter<Recipe, MyWaiterRecipeRecyclerViewAdapter.ViewHolder> {
    public interface OnRecipeClickListener {
        void onRecipeClick(Recipe recipe);
    }

    private OnRecipeClickListener listener;

    public MyWaiterRecipeRecyclerViewAdapter() {
        super(DIFF_CALLBACK);
    }

    // Setter for listener
    public void setOnRecipeClickListener(OnRecipeClickListener listener) {
        this.listener = listener;
    }

    // good for performance
    private static final DiffUtil.ItemCallback<Recipe> DIFF_CALLBACK = new DiffUtil.ItemCallback<Recipe>() {
        @Override
        public boolean areItemsTheSame(@NonNull Recipe oldItem, @NonNull Recipe newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Recipe oldItem, @NonNull Recipe newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                    oldItem.getDescription().equals(newItem.getDescription()) &&
                    Objects.equals(oldItem.getImagePath(), newItem.getImagePath());
        }
    };


    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new ViewHolder(FragmentWaiterRecipeItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {
        Recipe recipe = getItem(position);
        holder.recipe = recipe;
        holder.title.setText(recipe.getName());
        holder.description.setText(recipe.getDescription());

        holder.rating.setVisibility(android.view.View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRecipeClick(recipe);
            }
        });
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public final TextView title;
        public final TextView description;
        public final RatingBar rating;
        public Recipe recipe;

        public ViewHolder(FragmentWaiterRecipeItemBinding binding) {
            super(binding.getRoot());
            title = binding.textViewRecipeName;
            description = binding.textViewRecipeDescription;
            rating = binding.ratingBar;
        }

        @Override
        public String toString() {
            return super.toString() + " '" + title.getText() + "'";
        }
    }
}