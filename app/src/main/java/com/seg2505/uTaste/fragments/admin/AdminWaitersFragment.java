
package com.seg2505.uTaste.fragments.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.DividerItemDecoration;

import com.google.android.material.button.MaterialButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.User;

public class AdminWaitersFragment extends Fragment implements WaiterAdapter.Listener {

    private AdminWaitersViewModel vm;
    private WaiterAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_waiters, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        vm = new ViewModelProvider(this).get(AdminWaitersViewModel.class);

        RecyclerView rv = v.findViewById(R.id.rv_waiters);
        MaterialButton btnCreate = v.findViewById(R.id.btn_create_waiter);

        btnCreate.setOnClickListener(view -> showCreateDialog());

        adapter = new WaiterAdapter(this);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        rv.setAdapter(adapter);

        vm.getWaiters().observe(getViewLifecycleOwner(), adapter::submitList);
    }



    private void showCreateDialog() {
        View form = getLayoutInflater().inflate(R.layout.dialog_waiter_edit, null, false);
        TextInputEditText etFirst = form.findViewById(R.id.et_first_name);
        TextInputEditText etLast  = form.findViewById(R.id.et_last_name);
        TextInputEditText etEmail = form.findViewById(R.id.et_email);
        TextInputEditText etPwd   = form.findViewById(R.id.et_password);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.create_waiter_title)
                .setView(form)
                .setPositiveButton(R.string.action_create, (d, which) -> {
                    String fn = str(etFirst), ln = str(etLast), em = str(etEmail), pw = str(etPwd);
                    if (fn.isEmpty() || ln.isEmpty() || em.isEmpty() || pw.length() < 6) {
                        Toast.makeText(requireContext(), R.string.error_invalid_fields, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    vm.createWaiter(fn, ln, em, pw);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showEditDialog(User u) {
        View form = getLayoutInflater().inflate(R.layout.dialog_waiter_edit, null, false);
        TextInputEditText etFirst = form.findViewById(R.id.et_first_name);
        TextInputEditText etLast  = form.findViewById(R.id.et_last_name);
        TextInputEditText etEmail = form.findViewById(R.id.et_email);
        TextInputEditText etPwd   = form.findViewById(R.id.et_password);

        etFirst.setText(u.firstName);
        etLast.setText(u.lastName);
        etEmail.setText(u.email);
        etPwd.setHint(getString(R.string.hint_leave_blank_password));

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.edit_waiter_title)
                .setView(form)
                .setPositiveButton(R.string.action_save, (d, which) -> {
                    String fn = str(etFirst), ln = str(etLast), em = str(etEmail), pw = str(etPwd);
                    if (fn.isEmpty() || ln.isEmpty() || em.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.error_invalid_fields, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    vm.updateWaiter(u, fn, ln, em, pw);
                })

                // Delete button now opens confirmation window instead of deleting immediately
                .setNeutralButton(R.string.action_delete, (d, which) -> {
                    confirmDelete(u); //Delete button now opens confirmation window instead of deleting immediately
                })


                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
    private void confirmDelete(User u) { //Confirmation window added when deleting Waiter profile
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_waiter_title)
                .setMessage(R.string.delete_waiter_message)
                .setPositiveButton(R.string.action_delete, (d, w) -> vm.deleteWaiter(u))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static String str(TextInputEditText e){ return e.getText()==null? "" : e.getText().toString().trim(); }

    @Override public void onEdit(User u) { showEditDialog(u); }
    @Override public void onDelete(User u) { confirmDelete(u); } // CHANGED
}
