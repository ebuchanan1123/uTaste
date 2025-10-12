package com.seg2505.uTaste.fragments.admin;


import android.widget.Button;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.DividerItemDecoration;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;


import com.seg2505.uTaste.R;
import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserRepository;
import com.seg2505.uTaste.databinding.DialogWaiterEditBinding;
import com.seg2505.uTaste.databinding.FragmentAdminWaitersBinding;
import com.seg2505.uTaste.utils.UserHelpers;

import java.util.ArrayList;
import java.util.concurrent.Executors;

/**
 * Fragment for Admin to manage Waiters (create, edit, delete).
 */
public class AdminWaitersFragment extends Fragment implements WaiterAdapter.Listener {

    private AdminWaitersViewModel vm;
    private WaiterAdapter adapter;
    private FragmentAdminWaitersBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminWaitersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        vm = new ViewModelProvider(this).get(AdminWaitersViewModel.class);

        binding.btnCreateWaiter.setOnClickListener(view -> showCreateDialog());

        adapter = new WaiterAdapter(this);
        binding.rvWaiters.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvWaiters.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        binding.rvWaiters.setAdapter(adapter);

        vm.getWaiters().observe(getViewLifecycleOwner(), adapter::submitList);

        loadEmailList();
    }

    /**
     * Shows a dialog to create a new Waiter.
     * Validates input and shows errors if any.
     * On successful validation, creates the Waiter and updates the ViewModel.
     */
    private void showCreateDialog() {
        final DialogWaiterEditBinding waiterEditBinding = DialogWaiterEditBinding.inflate(getLayoutInflater());

        final AlertDialog dlg = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.create_waiter_title)
                .setView(waiterEditBinding.getRoot())
                .setPositiveButton(R.string.action_create, null)
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        dlg.setOnShowListener(d -> {
            Button createBtn = dlg.getButton(AlertDialog.BUTTON_POSITIVE);
            createBtn.setOnClickListener(v -> {
                final String first = String.valueOf(waiterEditBinding.etFirstName.getText()).trim();
                final String last  = String.valueOf(waiterEditBinding.etLastName.getText()).trim();
                final String email = String.valueOf(waiterEditBinding.etEmail.getText()).trim();

                String firstNameErr = UserHelpers.getIfErrorFirstName(first);
                String lastNameErr = UserHelpers.getIfErrorLastName(last);
                String emailErr = UserHelpers.getIfErrorEmail(email);

                if (vm.getAllEmails().contains(email.toLowerCase())) {
                    emailErr = getString(R.string.error_email_in_use);
                }

                waiterEditBinding.tilFirstName.setError(firstNameErr);
                waiterEditBinding.tilLastName.setError(lastNameErr);
                waiterEditBinding.tilEmail.setError(emailErr);

                if (firstNameErr != null || lastNameErr != null || emailErr != null) return;

                User u = new User(first, last, email, Role.WAITER);

                vm.insert(u);
                dlg.dismiss();

                //quick fix for out of date list of emails TODO make better.
                loadEmailList();
            });
        });

        dlg.show();
    }

    /**
     * Shows a dialog to edit an existing Waiter.
     * Validates input and shows errors if any.
     * On successful validation, updates the Waiter and updates the ViewModel.
     * Also provides an option to reset the Waiter's password to default.
     * @param u The User (Waiter) to be edited.
     */
    private void showEditDialog(final User u) {
        final DialogWaiterEditBinding waiterEditBinding = DialogWaiterEditBinding.inflate(getLayoutInflater());

        waiterEditBinding.etFirstName.setText(u.getFirstName());
        waiterEditBinding.etLastName.setText(u.getLastName());
        waiterEditBinding.etEmail.setText(u.getEmail());

        final AlertDialog dlg = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.edit_waiter_title)
                .setView(waiterEditBinding.getRoot())
                .setPositiveButton(R.string.action_save, null)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(R.string.reset_to_default_password, null)
                .create();

        dlg.setOnShowListener(d -> {
            Button saveBtn  = dlg.getButton(AlertDialog.BUTTON_POSITIVE);
            Button resetBtn = dlg.getButton(AlertDialog.BUTTON_NEUTRAL);

            saveBtn.setOnClickListener(v -> {


                final String first = String.valueOf(waiterEditBinding.etFirstName.getText()).trim();
                final String last  = String.valueOf(waiterEditBinding.etLastName.getText()).trim();
                final String email = String.valueOf(waiterEditBinding.etEmail.getText()).trim();

                String firstNameErr = UserHelpers.getIfErrorFirstName(first);
                String lastNameErr = UserHelpers.getIfErrorLastName(last);
                String emailErr = UserHelpers.getIfErrorEmail(email);

                ArrayList<String> emailsWithoutSelf = new ArrayList<>(vm.getAllEmails());
                emailsWithoutSelf.remove(u.getEmail().toLowerCase());

                if (emailsWithoutSelf.contains(email.toLowerCase())) {
                    emailErr = getString(R.string.error_email_in_use);
                }

                waiterEditBinding.tilFirstName.setError(firstNameErr);
                waiterEditBinding.tilLastName.setError(lastNameErr);
                waiterEditBinding.tilEmail.setError(emailErr);

                if (firstNameErr != null || lastNameErr != null || emailErr != null) return;

                u.setFirstName(first);
                u.setLastName(last);
                u.setEmail(email);

                vm.update(u);
                dlg.dismiss();
                //quick fix for out of date list of emails TODO make better.
                loadEmailList();

            });

            resetBtn.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.reset_to_default_password)
                    .setMessage(R.string.reset_password_confirm)
                    .setPositiveButton(R.string.action_confirm, (dd, w) -> {
                        u.resetPwd();
                        vm.update(u);
                        dlg.dismiss();
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show());
        });

        dlg.show();
    }

    private void loadEmailList() {
        UserRepository ur = new UserRepository(requireActivity().getApplication()); // TODO this should be in the view model
        Executors.newSingleThreadExecutor().execute(()-> vm.allEmails.postValue(ur.getAllEmailsSync()));

    }

    /**
     * Shows a confirmation dialog before deleting a Waiter.
     * On confirmation, deletes the Waiter and updates the ViewModel.
     * @param u The User (Waiter) to be deleted.
     */
    private void confirmDelete(User u) { //Confirmation window added when deleting Waiter profile
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_waiter_title)
                .setMessage(R.string.delete_waiter_message)
                .setPositiveButton(R.string.action_delete, (d, w) -> vm.deleteWaiter(u))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
    
    // implementing WaiterAdapter.Listener
    @Override public void onEdit(User u) { showEditDialog(u); }
    @Override public void onDelete(User u) { confirmDelete(u); }


}