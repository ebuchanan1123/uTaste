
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

public class WaiterAdapter extends RecyclerView.Adapter<WaiterAdapter.VH> {

    public interface Listener {
        void onEdit(User u);
        void onDelete(User u);
    }

    private final Listener listener;
    private final List<User> items = new ArrayList<>();

    public WaiterAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submitList(List<User> users) {
        items.clear();
        if (users != null) items.addAll(users);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_waiter_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        User u = items.get(pos);

        h.name.setText(u.getFullName() + " " + u.getLastName());
        h.email.setText(u.getEmail());
        int resId = u.getPfpResId() != 0 ? u.getPfpResId() : R.drawable.profile_circle; // fallback optional
        h.pfp.setImageResource(resId); // or h.pfp.setImageResource(resId);
        h.itemView.setOnClickListener(v -> listener.onEdit(u));
        h.btnEdit.setOnClickListener(v -> listener.onEdit(u));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(u));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, email;
        private ImageView pfp = itemView.findViewById(R.id.ivPfp);

        ImageButton btnEdit, btnDelete;

        VH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tv_name);
            email = itemView.findViewById(R.id.tv_email);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);

        }
    }
}
