package com.seg2505.uTaste.fragments.waiter;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.Recipe;
import com.seg2505.uTaste.data.Review;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.fragments.chef.RecipeViewModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fragment for recording a new review
 */
public class RecordSaleFragment extends Fragment implements RecordSaleAdapter.OnRecipeClickListener {

    private WaiterViewModel waiterViewModel;
    private RecipeViewModel recipeViewModel;
    private UserViewModel userViewModel;
    private RecordSaleAdapter adapter;
    private RecyclerView recyclerView;
    private TextView textViewEmptyState;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        waiterViewModel = new ViewModelProvider(requireActivity()).get(WaiterViewModel.class);
        recipeViewModel = new ViewModelProvider(requireActivity()).get(RecipeViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_record_sale, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_recipes);
        textViewEmptyState = view.findViewById(R.id.text_view_empty_state);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RecordSaleAdapter(getContext(), this);
        recyclerView.setAdapter(adapter);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recipeViewModel.getAllRecipes().observe(getViewLifecycleOwner(), recipes -> {
            if (recipes == null || recipes.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                textViewEmptyState.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                textViewEmptyState.setVisibility(View.GONE);
                adapter.submitList(recipes);
            }
        });
    }

    @Override
    public void onRecipeClick(Recipe recipe) {
        showNewReviewDialog(recipe);
    }


    private void showNewReviewDialog(Recipe recipe) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_new_review, null);

        TextView textViewRecipeName = dialogView.findViewById(R.id.text_view_recipe_name);
        RatingBar ratingBar = dialogView.findViewById(R.id.rating_bar_review);
        EditText editTextComment = dialogView.findViewById(R.id.edit_text_comment);

        textViewRecipeName.setText(recipe.getName());
        ratingBar.setRating(0);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Record Sale")
                .setView(dialogView)
                .setPositiveButton("Submit", null) // Set to null initially
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                int rating = (int) ratingBar.getRating();
                String comment = editTextComment.getText().toString().trim();

                // Validation
                if (rating < 1 || rating > 5) {
                    Toast.makeText(requireContext(), "Please select a rating", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Show confirmation dialog
                showConfirmationDialog(recipe, rating, comment, dialog);
            });
        });

        dialog.show();
    }

    private void showConfirmationDialog(Recipe recipe, int rating, String comment, AlertDialog parentDialog) {
        String message = "Record this sale?\n\n" +
                "Recipe: " + recipe.getName() + "\n" +
                "Rating: " + rating + " star" + (rating > 1 ? "s" : "") + "\n" +
                (comment.isEmpty() ? "" : "Comment: " + comment);

        new AlertDialog.Builder(requireContext())
                .setTitle("Confirm Sale")
                .setMessage(message)
                .setPositiveButton("Confirm", (dialog, which) -> {
                    saveReview(recipe, rating, comment);
                    parentDialog.dismiss();
                })
                .setNegativeButton("Back", null)
                .show();
    }

    private void saveReview(Recipe recipe, int rating, String comment) {
        // Get current user ID
        if (userViewModel.userLiveData.getValue() == null) {
            Toast.makeText(requireContext(), "Error: User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        int waiterId = userViewModel.userLiveData.getValue().getUid();
        Review review = Review.create(recipe.getId(), waiterId, rating, comment);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                long reviewId = waiterViewModel.insertReview(review).get();
                handler.post(() -> {
                    Toast.makeText(requireContext(),
                            "Sale recorded successfully!", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                handler.post(() -> {
                    Toast.makeText(requireContext(),
                            "Error recording sale: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}