package com.seg2505.uTaste.fragments.chef;

import static com.seg2505.uTaste.utils.MiscUtils.formatDate;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.Recipe;

import java.util.HashSet;
import java.util.Set;

public class RecipeAdapter extends ListAdapter<Recipe, RecipeAdapter.RecipeViewHolder> {

    private final Context context;
    private final Set<Integer> expandedRecipeIds = new HashSet<>(); // since i dont care if its not persistent

    public RecipeAdapter(Context context) {
        super(DIFF_CALLBACK);
        this.context = context;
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
                   oldItem.getIngredients().equals(newItem.getIngredients());
        }
    };

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = getItem(position);
        holder.recipeName.setText(recipe.getName());
        holder.recipeDescription.setText(recipe.getDescription());
        holder.recipeIngredients.setText(recipe.getIngredients());

        if (recipe.getImageResId() != 0) {
            holder.recipeImage.setImageResource(recipe.getImageResId());
        } else {
            holder.recipeImage.setImageResource(R.drawable.chicken); // default image TODO: have a better default
        }

        holder.createdAt.setText(formatDate(recipe.getCreatedAt()));
        holder.lastModified.setText(formatDate(recipe.getLastModified()));

        // init styling
        boolean isExpanded = expandedRecipeIds.contains(recipe.getId());
        holder.expandableLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        holder.expandButton.setRotation(isExpanded ? 0f : 180f);

        MaterialCardView cardView = (MaterialCardView) holder.itemView;

        if (isExpanded) {
            cardView.setStrokeColor(ContextCompat.getColor(context, R.color.primary));
            holder.recipeDescription.setMaxLines(Integer.MAX_VALUE);
            holder.recipeDescription.setEllipsize(null);

        } else {
            cardView.setStrokeColor(ContextCompat.getColor(context, R.color.purple_dim));
            holder.recipeDescription.setMaxLines(2);
            holder.recipeDescription.setEllipsize(TextUtils.TruncateAt.END);

        }

        View.OnClickListener expandClickListener = v -> handleExpandClick(holder, recipe, cardView);
        cardView.setOnClickListener(expandClickListener);
        holder.expandButton.setOnClickListener(expandClickListener);

        holder.openBtn.setOnClickListener(v -> openRecipe(v, recipe));

        // so you can scroll the rating (it didnt work because of the scrolling of the list...)
        holder.ratingsScrollView.setOnTouchListener((v, event) -> {
            v.getParent().requestDisallowInterceptTouchEvent(true);
            return false;
        });
    }

    private void openRecipe(View v, Recipe recipe) {
        Bundle bundle = new Bundle();
        bundle.putInt("recipeId", recipe.getId());
        Navigation.findNavController(v).navigate(R.id.action_RecipesListFragment_to_recipeDetailsFragment, bundle);
    }

    private void handleExpandClick(@NonNull RecipeViewHolder holder, Recipe recipe, MaterialCardView cardView) {
        boolean isExpanded = expandedRecipeIds.contains(recipe.getId());
        if (isExpanded) {
            expandedRecipeIds.remove(recipe.getId());
        } else {
            expandedRecipeIds.add(recipe.getId());
        }
        boolean nowExpanded = !isExpanded;


        // updating styling TODO: this doesnt work reliably (some times its not ellipsized even tho its collapsed)
        if (nowExpanded) {
            cardView.setStrokeColor(ContextCompat.getColor(context, R.color.primary));
            holder.recipeDescription.setMaxLines(Integer.MAX_VALUE);
            holder.recipeDescription.setEllipsize(null);
        } else {
            cardView.setStrokeColor(ContextCompat.getColor(context, R.color.purple_dim));
            holder.recipeDescription.setMaxLines(2);
            holder.recipeDescription.setEllipsize(TextUtils.TruncateAt.END);
        }


        // Animate the button rotation
        holder.expandButton.animate()
                .rotation(nowExpanded ? 0f : 180f)
                .setInterpolator(new BounceInterpolator())
                .setDuration(500)
                .start();

        // Animate the layout changes
        if (nowExpanded) {
            expandView(holder.expandableLayout);
        } else {
            collapseView(holder.expandableLayout);
        }
    }

    private void expandView(final View view) {
        view.measure(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        final int targetHeight = view.getMeasuredHeight();

        view.getLayoutParams().height = 0;
        view.setVisibility(View.VISIBLE);
        ValueAnimator va = ValueAnimator.ofInt(0, targetHeight);
        va.addUpdateListener(animation -> {
            view.getLayoutParams().height = (Integer) animation.getAnimatedValue();
            view.requestLayout();
        });
        va.setInterpolator(new AccelerateDecelerateInterpolator());
        va.setDuration(500);
        va.start();
    }

    private void collapseView(final View view) {
        final int initialHeight = view.getMeasuredHeight();

        ValueAnimator va = ValueAnimator.ofInt(initialHeight, 0);
        va.addUpdateListener(animation -> {
            view.getLayoutParams().height = (Integer) animation.getAnimatedValue();
            view.requestLayout();
            if ((Integer) animation.getAnimatedValue() == 0) {
                view.setVisibility(View.GONE);
            }
        });
        va.setInterpolator(new AccelerateDecelerateInterpolator());
        va.setDuration(500);
        va.start();
    }

    public class RecipeViewHolder extends RecyclerView.ViewHolder {

        TextView recipeName, recipeDescription, recipeIngredients, createdAt, lastModified;
        ImageView recipeImage;
        LinearLayout expandableLayout;
        ImageButton expandButton;
        Button openBtn;
        NestedScrollView ratingsScrollView;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            recipeName = itemView.findViewById(R.id.text_view_recipe_name);
            recipeDescription = itemView.findViewById(R.id.text_view_recipe_description);
            recipeIngredients = itemView.findViewById(R.id.text_view_recipe_ingredients);
            recipeImage = itemView.findViewById(R.id.image_view_recipe_image);
            expandableLayout = itemView.findViewById(R.id.expandable_layout);
            expandButton = itemView.findViewById(R.id.button_expand);
            openBtn = itemView.findViewById(R.id.open_btn);
            createdAt = itemView.findViewById(R.id.tv_created_at);
            lastModified = itemView.findViewById(R.id.tv_last_modified);
            ratingsScrollView = itemView.findViewById(R.id.ratings_scroll_view);
        }
    }
}
