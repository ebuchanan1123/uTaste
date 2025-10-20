package com.seg2505.uTaste.fragments.chef;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

import com.google.android.material.card.MaterialCardView;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.models.Recipe;

import java.util.ArrayList;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private Context context;
    private ArrayList<Recipe> recipes;

    public RecipeAdapter(Context context, ArrayList<Recipe> recipes) {
        this.context = context;
        this.recipes = recipes;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);
        holder.recipeName.setText(recipe.getName());
        holder.recipeDescription.setText(recipe.getDescription());
        holder.recipeIngredients.setText(recipe.getIngredients());

        if (recipe.getImageResId() != 0) {
            holder.recipeImage.setImageResource(recipe.getImageResId());
        }

        boolean isExpanded = recipe.isExpanded();
        holder.expandableLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        holder.expandButton.setRotation(isExpanded ? 180f : 0f);

        MaterialCardView cardView = (MaterialCardView) holder.itemView;
        // init styling
        if (isExpanded) {
            cardView.setStrokeColor(ContextCompat.getColor(context, R.color.primary));

        } else {
            cardView.setStrokeColor(ContextCompat.getColor(context, R.color.purple_dim));

        }
        
        cardView.setOnClickListener(v -> handleExpandClick(holder, recipe, cardView));
        holder.expandButton.setOnClickListener(v -> handleExpandClick(holder, recipe, cardView));

        holder.editButton.setOnClickListener(v -> {
            Toast.makeText(context, "Edit button clicked for " + recipe.getName(), Toast.LENGTH_SHORT).show();
        });
    }

    private void handleExpandClick(@NonNull RecipeViewHolder holder, Recipe recipe, MaterialCardView cardView) {
        boolean wasExpanded = recipe.isExpanded();
        recipe.setExpanded(!wasExpanded);

        // updating styling
        if (recipe.isExpanded()) {
            cardView.setStrokeColor(ContextCompat.getColor(context, R.color.primary));
        } else {
            cardView.setStrokeColor(ContextCompat.getColor(context, R.color.purple_dim));
        }


        // Animate the button rotation
        holder.expandButton.animate()
                .rotation(wasExpanded ? 0f : 180f)
                .setInterpolator(new BounceInterpolator())
                .setDuration(800)
                .start();

        // Animate the layout changes
        AutoTransition transition = new AutoTransition();
        transition.setDuration(150);
        transition.setInterpolator(new AccelerateDecelerateInterpolator());
        TransitionManager.beginDelayedTransition((ViewGroup) holder.itemView.getParent(), transition);

        holder.expandableLayout.setVisibility(recipe.isExpanded() ? View.VISIBLE : View.GONE);
    }


    @Override
    public int getItemCount() {
        return recipes.size();
    }

    public class RecipeViewHolder extends RecyclerView.ViewHolder {

        TextView recipeName, recipeDescription, recipeIngredients;
        ImageView recipeImage;
        LinearLayout expandableLayout;
        ImageButton expandButton, editButton;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            recipeName = itemView.findViewById(R.id.text_view_recipe_name);
            recipeDescription = itemView.findViewById(R.id.text_view_recipe_description);
            recipeIngredients = itemView.findViewById(R.id.text_view_recipe_ingredients);
            recipeImage = itemView.findViewById(R.id.image_view_recipe_image);
            expandableLayout = itemView.findViewById(R.id.expandable_layout);
            expandButton = itemView.findViewById(R.id.button_expand);
            editButton = itemView.findViewById(R.id.button_edit);
        }
    }
}
