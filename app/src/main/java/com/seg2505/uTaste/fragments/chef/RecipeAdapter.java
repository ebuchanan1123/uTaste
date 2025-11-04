package com.seg2505.uTaste.fragments.chef;

import static android.view.View.GONE;
import static com.seg2505.uTaste.utils.MiscUtils.formatDate;

import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.IngredientViewModel;
import com.seg2505.uTaste.data.Recipe;
import com.seg2505.uTaste.data.RecipeIngredientWithIngredient;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class RecipeAdapter extends ListAdapter<Recipe, RecipeAdapter.RecipeViewHolder> {

    private final Context context;
    private final Set<Integer> expandedRecipeIds = new HashSet<>(); // since i dont care if its not persistent

    private IngredientViewModel ingredientViewModel;
    private LifecycleOwner lifecycleOwner;



    public RecipeAdapter(Context context, IngredientViewModel ingredientViewModel, LifecycleOwner lifecycleOwner) {
        super(DIFF_CALLBACK);
        this.context = context;
        this.ingredientViewModel = ingredientViewModel;
        this.lifecycleOwner = lifecycleOwner;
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
        holder.ratingBar.setRating(recipe.getRatingAverage5Stars());

        if (recipe.getImagePath() != null && !recipe.getImagePath().isEmpty()) {
            Glide.with(context)
                    .load(recipe.getImagePath())
                    .into(holder.recipeImage);
        }

        holder.createdAt.setText(formatDate(recipe.getCreatedAt()));
        holder.lastModified.setText(formatDate(recipe.getLastModified()));

        // init styling
        boolean isExpanded = expandedRecipeIds.contains(recipe.getId());
        holder.expandableLayout.setVisibility(isExpanded ? View.VISIBLE : GONE);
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


        ingredientViewModel.getIngredientsForRecipe(recipe.getId()).observe(lifecycleOwner, recipeIngredientsWithIngredient -> {
            holder.recipeIngredients.setText(getIngredientsString(recipe.getName() ,recipeIngredientsWithIngredient));
        });

    }

    private String getIngredientsString(String recipeName, List<RecipeIngredientWithIngredient> recipeIngredientsWithIngredient) {
        StringBuilder ingredients = new StringBuilder();

        for (int i = 0; i < recipeIngredientsWithIngredient.size(); i++) {
            RecipeIngredientWithIngredient recipeIngredientWithIngredient = recipeIngredientsWithIngredient.get(i);
            ingredients.append(recipeIngredientWithIngredient.ingredient.getName());
            if (i < recipeIngredientsWithIngredient.size() - 1) ingredients.append(" • ");

        }

        Log.d("Ingredients", recipeName+" : "+ingredients);

        return ingredients.toString();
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


        // Animate

        holder.expandButton.animate()
                .rotation(nowExpanded ? 0f : 180f)
                .setInterpolator(new BounceInterpolator())
                .setDuration(500)
                .start();

        if (nowExpanded) {
            expandView(holder.expandableLayout);
        } else {
            collapseView(holder.expandableLayout);
        }
    }

    /*
    * Animates the expandable layout (OPEN)
    * */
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

    /*
     * Animates the expandable layout (CLOSE)
     * */
    private void collapseView(final View view) {
        final int initialHeight = view.getMeasuredHeight();

        ValueAnimator va = ValueAnimator.ofInt(initialHeight, 0);
        va.addUpdateListener(animation -> {
            view.getLayoutParams().height = (Integer) animation.getAnimatedValue();
            view.requestLayout();
            if ((Integer) animation.getAnimatedValue() == 0) {
                view.setVisibility(GONE);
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
        RatingBar ratingBar;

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
            ratingBar = itemView.findViewById(R.id.rating_bar);
        }
    }
}
