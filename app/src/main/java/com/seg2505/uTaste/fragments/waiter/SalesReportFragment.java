package com.seg2505.uTaste.fragments.waiter;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.Recipe;
import com.seg2505.uTaste.fragments.chef.RecipeViewModel;

/**
 * Fragment displaying the sales report.
 * Click on a recipe to see its reviews.
 */
public class SalesReportFragment extends Fragment {

    private WaiterViewModel waiterViewModel;
    private RecipeViewModel recipeViewModel;
    private SalesReportAdapter adapter;
    private RecyclerView recyclerView;
    private TextView textViewTotalSales;
    private TextView textViewEmptyState;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        waiterViewModel = new ViewModelProvider(requireActivity()).get(WaiterViewModel.class);
        recipeViewModel = new ViewModelProvider(requireActivity()).get(RecipeViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sales_report, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_sales_report);
        textViewTotalSales = view.findViewById(R.id.text_view_total_sales);
        textViewEmptyState = view.findViewById(R.id.text_view_empty_state);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new SalesReportAdapter(getContext(), waiterViewModel, getViewLifecycleOwner());
        recyclerView.setAdapter(adapter);

        // Set click listener to show reviews
        adapter.setOnRecipeClickListener(this::showReviewsDialog);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recipeViewModel.getAllRecipes().observe(getViewLifecycleOwner(), recipes -> {
            if (recipes == null || recipes.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                textViewEmptyState.setVisibility(View.VISIBLE);
                textViewEmptyState.setText("No recipes available");
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                textViewEmptyState.setVisibility(View.GONE);
                adapter.submitList(recipes);
            }
        });

        waiterViewModel.getTotalReviewCount().observe(getViewLifecycleOwner(), count -> {
            if (count != null) {
                textViewTotalSales.setText("Total Sales: " + count);
            } else {
                textViewTotalSales.setText("Total Sales: 0");
            }
        });
    }

    /**
     * Show dialog with all reviews for a recipe
     */
    private void showReviewsDialog(Recipe recipe) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_reviews_list, null);

        RecyclerView recyclerViewReviews = dialogView.findViewById(R.id.recycler_view_reviews);
        TextView textViewEmpty = dialogView.findViewById(R.id.text_view_empty);

        recyclerViewReviews.setLayoutManager(new LinearLayoutManager(requireContext()));
        ReviewListAdapter reviewAdapter = new ReviewListAdapter();
        recyclerViewReviews.setAdapter(reviewAdapter);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Reviews - " + recipe.getName())
                .setView(dialogView)
                .setPositiveButton("Close", null)
                .create();

        // Observe reviews for this recipe
        waiterViewModel.getReviewsWithWaiterForRecipe(recipe.getId()).observe(getViewLifecycleOwner(), reviews -> {
            if (reviews == null || reviews.isEmpty()) {
                recyclerViewReviews.setVisibility(View.GONE);
                textViewEmpty.setVisibility(View.VISIBLE);
            } else {
                recyclerViewReviews.setVisibility(View.VISIBLE);
                textViewEmpty.setVisibility(View.GONE);
                reviewAdapter.setReviews(reviews);
            }
        });

        dialog.show();
    }
}