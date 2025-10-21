
package com.seg2505.uTaste.fragments.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.User;

import java.util.ArrayList;
import java.util.List;
/**
 * RecyclerView Adapter for displaying a list of Waiters.
 * Handles the display and interaction logic for each Waiter item.
 * Has a RecyclerView.ViewHolder inner class to hold item views.
 */
public class WaiterAdapter extends RecyclerView.Adapter<WaiterAdapter.WaiterVH> {
    /**
     * Listener interface for handling edit and delete actions on Waiter items.
     */
    public interface Listener {
        void onEdit(User u);
        void onDelete(User u);
    }

    private final Listener listener;
    private final List<User> items = new ArrayList<>();

    /**
     * Constructor for WaiterAdapter.
     * @param listener Listener for handling edit and delete actions.
     */
    public WaiterAdapter(Listener listener) {
        this.listener = listener;
    }

    /**
     * Submits a new list of Waiters to the adapter.
     * @param users List of Waiters to display.
     */
    public void submitList(List<User> users) {
        items.clear();
        if (users != null) items.addAll(users);
        notifyDataSetChanged();
    }

    @NonNull 
    @Override
    public WaiterVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_waiter_row, parent, false);
        return new WaiterVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull WaiterVH h, int pos) {
        User u = items.get(pos);

        h.name.setText(u.getFullName());
        h.email.setText(u.getEmail());
        int resId = u.getPfpResIdSafe() != 0 ? u.getPfpResIdSafe() : R.drawable.profile_circle; // fallback optional
        h.pfp.setImageResource(resId); // or h.pfp.setImageResource(resId);
        h.itemView.setOnClickListener(v -> listener.onEdit(u));
        h.btnEdit.setOnClickListener(v -> listener.onEdit(u));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(u));
    }

    @Override public int getItemCount() { return items.size(); }

    /**
     * RecyclerView.ViewHolder class for Waiter items.
     * Holds references to the views in each item layout.
     */
    static class WaiterVH extends RecyclerView.ViewHolder {
        TextView name, email;
        ImageView pfp;
        ImageButton btnEdit, btnDelete;

        WaiterVH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tv_name);
            email = itemView.findViewById(R.id.tv_email);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
            pfp = itemView.findViewById(R.id.ivPfp);

        }
    }
}
