package com.seg2505.uTaste.fragments.waiter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.ReviewWithWaiter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying reviews in a dialog/list
 */
public class ReviewListAdapter extends RecyclerView.Adapter<ReviewListAdapter.ViewHolder> {

    private List<ReviewWithWaiter> reviews = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault());

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReviewWithWaiter item = reviews.get(position);

        // Rating
        holder.ratingBar.setRating(item.review.getRating());
        holder.textViewRating.setText(String.valueOf(item.review.getRating()));

        // Comment
        String comment = item.review.getComment();
        if (comment != null && !comment.isEmpty()) {
            holder.textViewComment.setText(comment);
            holder.textViewComment.setVisibility(View.VISIBLE);
        } else {
            holder.textViewComment.setVisibility(View.GONE);
        }

        // Waiter name
        holder.textViewWaiter.setText("Recorded by: " + item.getWaiterName());

        // Date
        if (item.review.getCreatedAt() != null) {
            holder.textViewDate.setText(dateFormat.format(item.review.getCreatedAt()));
        } else {
            holder.textViewDate.setText("");
        }
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }

    public void setReviews(List<ReviewWithWaiter> newReviews) {
        this.reviews.clear();
        if (newReviews != null) {
            this.reviews.addAll(newReviews);
        }
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        RatingBar ratingBar;
        TextView textViewRating;
        TextView textViewComment;
        TextView textViewWaiter;
        TextView textViewDate;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ratingBar = itemView.findViewById(R.id.rating_bar);
            textViewRating = itemView.findViewById(R.id.text_view_rating);
            textViewComment = itemView.findViewById(R.id.text_view_comment);
            textViewWaiter = itemView.findViewById(R.id.text_view_waiter);
            textViewDate = itemView.findViewById(R.id.text_view_date);
        }
    }
}