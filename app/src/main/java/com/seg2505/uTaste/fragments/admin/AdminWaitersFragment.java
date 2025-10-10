
package com.seg2505.uTaste.fragments.admin;


import android.widget.Button;
import android.util.Patterns;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.DividerItemDecoration;

import com.google.android.material.button.MaterialButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;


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



    // CHANGED: no password field; keep dialog open on validation errors; check duplicates
    // CHANGED: duplicate-email check uses explicit UserRepository.BoolCallback (no lambda cast)
    private void showCreateDialog() {
        final View content = getLayoutInflater().inflate(R.layout.dialog_waiter_edit, null, false);

        final TextInputLayout tilFirst = content.findViewById(R.id.til_first_name);
        final TextInputLayout tilLast  = content.findViewById(R.id.til_last_name);
        final TextInputLayout tilEmail = content.findViewById(R.id.til_email);
        final TextInputEditText etFirst = content.findViewById(R.id.et_first_name);
        final TextInputEditText etLast  = content.findViewById(R.id.et_last_name);
        final TextInputEditText etEmail = content.findViewById(R.id.et_email);

        final AlertDialog dlg = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.create_waiter_title)
                .setView(content)
                .setPositiveButton(R.string.action_create, null) // attach after show() so it won't auto-dismiss
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        dlg.setOnShowListener(d -> {
            Button createBtn = dlg.getButton(AlertDialog.BUTTON_POSITIVE);
            createBtn.setOnClickListener(v -> {
                tilFirst.setError(null);
                tilLast.setError(null);
                tilEmail.setError(null);

                final String first = String.valueOf(etFirst.getText()).trim();
                final String last  = String.valueOf(etLast.getText()).trim();
                final String email = String.valueOf(etEmail.getText()).trim();

                boolean ok = true;
                if (first.isEmpty()) { tilFirst.setError(getString(R.string.error_invalid_fields)); ok = false; }
                if (last.isEmpty())  { tilLast.setError(getString(R.string.error_invalid_fields)); ok = false; }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    tilEmail.setError(getString(R.string.error_invalid_email)); // add this string if you don't have it
                    ok = false;
                }
                if (!ok) return; // stay in dialog

                // CHANGED: use explicit repo callback to avoid ClassCastException
                createBtn.setEnabled(false);
                vm.emailExists(email, exists -> {
                    createBtn.setEnabled(true);
                    if (exists) {
                        tilEmail.setError(getString(R.string.error_email_in_use));
                    } else {
                        vm.createWaiter(first, last, email); // VM hashes default password internally
                        dlg.dismiss();
                    }
                });
            });
        });

        dlg.show();
    }



    // CHANGED: no password editing; add "Reset password to default" neutral action; keep dialog open on errors
    // CHANGED: no password editing here; add explicit repo callback for duplicate check; add reset button handler
    private void showEditDialog(final User u) {
        final View content = getLayoutInflater().inflate(R.layout.dialog_waiter_edit, null, false);

        final TextInputLayout tilFirst = content.findViewById(R.id.til_first_name);
        final TextInputLayout tilLast  = content.findViewById(R.id.til_last_name);
        final TextInputLayout tilEmail = content.findViewById(R.id.til_email);
        final TextInputEditText etFirst = content.findViewById(R.id.et_first_name);
        final TextInputEditText etLast  = content.findViewById(R.id.et_last_name);
        final TextInputEditText etEmail = content.findViewById(R.id.et_email);

        etFirst.setText(u.getFirstName());
        etLast.setText(u.getLastName());
        etEmail.setText(u.getEmail());

        final AlertDialog dlg = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.edit_waiter_title)
                .setView(content)
                .setPositiveButton(R.string.action_save, null)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(R.string.reset_to_default_password, null) // reset action
                .create();

        dlg.setOnShowListener(d -> {
            Button saveBtn  = dlg.getButton(AlertDialog.BUTTON_POSITIVE);
            Button resetBtn = dlg.getButton(AlertDialog.BUTTON_NEUTRAL);

            saveBtn.setOnClickListener(v -> {
                tilFirst.setError(null);
                tilLast.setError(null);
                tilEmail.setError(null);

                final String first = String.valueOf(etFirst.getText()).trim();
                final String last  = String.valueOf(etLast.getText()).trim();
                final String email = String.valueOf(etEmail.getText()).trim();

                boolean ok = true;
                if (first.isEmpty()) { tilFirst.setError(getString(R.string.error_invalid_fields)); ok = false; }
                if (last.isEmpty())  { tilLast.setError(getString(R.string.error_invalid_fields)); ok = false; }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    tilEmail.setError(getString(R.string.error_invalid_email));
                    ok = false;
                }
                if (!ok) return; // stay open

                if (!email.equalsIgnoreCase(u.getEmail())) {
                    // CHANGED: explicit repo callback (no lambda cast)
                    saveBtn.setEnabled(false);
                    vm.emailExists(email, exists -> {
                        saveBtn.setEnabled(true);
                        if (exists) {
                            tilEmail.setError(getString(R.string.error_email_in_use));
                        } else {
                            vm.updateWaiter(u, first, last, email);
                            dlg.dismiss();
                        }
                    });
                } else {
                    vm.updateWaiter(u, first, last, email);
                    dlg.dismiss();
                }
            });

            // CHANGED: "Reset to default password" (with confirmation)
            resetBtn.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.reset_to_default_password)
                    .setMessage(R.string.reset_password_confirm)
                    .setPositiveButton(R.string.action_confirm, (dd, w) -> vm.resetWaiterPassword(u))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show());
        });

        dlg.show();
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
