package com.seg2505.uTaste.fragments.waiter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.Recipe;

import java.util.Objects;

/**
 * Adapter for displaying recipe sales statistics in the sales report.
 * Clicking on a recipe shows its reviews.
 */
public class SalesReportAdapter extends ListAdapter<Recipe, SalesReportAdapter.ViewHolder> {

    /**
     * Listener for recipe clicks to show reviews
     */
    public interface OnRecipeClickListener {
        void onRecipeClick(Recipe recipe);
    }

    private final Context context;
    private final WaiterViewModel waiterViewModel;
    private final LifecycleOwner lifecycleOwner;
    private OnRecipeClickListener clickListener;

    public SalesReportAdapter(Context context, WaiterViewModel waiterViewModel, LifecycleOwner lifecycleOwner) {
        super(DIFF_CALLBACK);
        this.context = context;
        this.waiterViewModel = waiterViewModel;
        this.lifecycleOwner = lifecycleOwner;
    }

    /**
     * Set click listener for viewing reviews
     */
    public void setOnRecipeClickListener(OnRecipeClickListener listener) {
        this.clickListener = listener;
    }

    private static final DiffUtil.ItemCallback<Recipe> DIFF_CALLBACK = new DiffUtil.ItemCallback<Recipe>() {
        @Override
        public boolean areItemsTheSame(@NonNull Recipe oldItem, @NonNull Recipe newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Recipe oldItem, @NonNull Recipe newItem) {
            return oldItem.getName().equals(newItem.getName()) &&
                    Objects.equals(oldItem.getDescription(), newItem.getDescription());
        }
    };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_sales_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Recipe recipe = getItem(position);

        holder.textViewRecipeName.setText(recipe.getName());
        holder.textViewRecipeDescription.setText(recipe.getDescription());

        // Sales count for this recipe
        waiterViewModel.getSalesCountForRecipe(recipe.getId()).observe(lifecycleOwner, count -> {
            if (count != null && count > 0) {
                holder.textViewSalesCount.setText(count + " sale" + (count > 1 ? "s" : ""));
            } else {
                holder.textViewSalesCount.setText("No sales yet");
            }
        });

        // Average rating
        waiterViewModel.getAverageRatingForRecipe(recipe.getId()).observe(lifecycleOwner, avgRating -> {
            if (avgRating != null && avgRating > 0) {
                holder.ratingBar.setRating(avgRating);
                holder.textViewAverageRating.setText(String.format("%.1f", avgRating));
            } else {
                holder.ratingBar.setRating(0);
                holder.textViewAverageRating.setText("N/A");
            }
        });

        // Click to view reviews
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onRecipeClick(recipe);
            }
        });
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewRecipeName;
        TextView textViewRecipeDescription;
        TextView textViewSalesCount;
        TextView textViewAverageRating;
        RatingBar ratingBar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewRecipeName = itemView.findViewById(R.id.text_view_recipe_name);
            textViewRecipeDescription = itemView.findViewById(R.id.text_view_recipe_description);
            textViewSalesCount = itemView.findViewById(R.id.text_view_sales_count);
            textViewAverageRating = itemView.findViewById(R.id.text_view_average_rating);
            ratingBar = itemView.findViewById(R.id.rating_bar);
        }
    }
}