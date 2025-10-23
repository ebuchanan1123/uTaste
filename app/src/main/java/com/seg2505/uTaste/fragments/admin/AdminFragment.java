package com.seg2505.uTaste.fragments.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.seg2505.uTaste.R;


import androidx.appcompat.app.AlertDialog;

import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.data.AppDatabase;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.databinding.FragmentAdminHomeBinding;
import com.seg2505.uTaste.utils.UserHelpers;
import com.seg2505.uTaste.utils.UserLaunchNavigationHelper;
import com.seg2505.uTaste.data.UserRepository;

import android.widget.Toast;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;



/**
 * A fragment representing the Admin home screen.
 * Currently only has the option to delete the database.
 * */
public class AdminFragment extends Fragment {
    private UserRepository repo;

    private FragmentAdminHomeBinding binding;
    private UserViewModel userVm;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userVm = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        if (repo == null) repo = new UserRepository(requireActivity().getApplication());

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminHomeBinding.inflate(inflater, container, false);
        binding.setUserVm(userVm);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.cardManageWaiters.setOnClickListener(v -> {
            NavController nav = NavHostFragment.findNavController(this);
            nav.navigate(R.id.action_adminFragment_to_adminWaitersFragment);
        });


        binding.cardDeleteDB.setOnClickListener(v -> {
            onDeleteDBClicked();
        });

        View btnResetAdmin = view.findViewById(R.id.btn_reset_admin_pwd);
        View btnResetChef  = view.findViewById(R.id.btn_reset_chef_pwd);

        if (btnResetAdmin != null) {
            btnResetAdmin.setOnClickListener(v ->
                    showResetConfirm(Role.ADMIN,
                            "You are about to reset the admin account password. Are you sure whatever you are doing is worth it?")
            );
        }
        if (btnResetChef != null) {
            btnResetChef.setOnClickListener(v ->
                    showResetConfirm(Role.CHEF,
                            "You are about to reset the chef account password. Are you sure whatever you are doing is worth it?")
            );
        }

    }

    private void onDeleteDBClicked() {
        showDeleteDatabaseAlert(() -> {
            final String dbName = AppDatabase.DATABASE_NAME;
            try {
                AppDatabase.destroyInstance();

                boolean deleted = requireContext().deleteDatabase(dbName);
                if (deleted) {
                    Log.i("AdminFragment", "Database '" + dbName + "' deleted successfully.");

                    UserLaunchNavigationHelper.logout(requireActivity());

                    requireActivity().finish();
                } else {
                    Log.w("AdminFragment", "Failed to delete database '" + dbName + "'. It might not exist.");
                }
            } catch (Exception e) {
                Log.e("AdminFragment", "Error deleting database '" + dbName + "'", e);
            }
        });
    }

    //Warning before deleting database
    public void showDeleteDatabaseAlert(Runnable onConfirm) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.AppTheme_Dialog_Rounded);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_delete_db_layout, null);
        TextView msg = dialogView.findViewById(R.id.custom_dialog_message);
        msg.setText(getString(R.string.delete_db_message, UserHelpers.getDefaultPassword(Role.ADMIN), UserHelpers.getDefaultPassword(Role.CHEF)));
        builder.setView(dialogView);

        AlertDialog helpDialog = builder.create();

        Button gotItButton = dialogView.findViewById(R.id.btn_dialog_delete);
        gotItButton.setOnClickListener(v -> {
            onConfirm.run();
            helpDialog.dismiss();
        });

        Button cancelButton = dialogView.findViewById(R.id.btn_dialog_cancel);
        cancelButton.setOnClickListener(v -> helpDialog.dismiss());

        helpDialog.show();
    }

    private void showResetConfirm(Role role, String message) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Reset password to default")
                .setMessage(message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("Reset", (d, w) -> {
                    // 1) look up the user by role
                    repo.getOneByRole(role, user -> {
                        String who = (role == Role.ADMIN) ? "Admin" : "Chef";
                        if (user == null) {
                            Toast.makeText(requireContext(),
                                    "Could not find " + who + " user.",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        // 2) reset with the single generic method
                        repo.resetPasswordToDefault(user, success -> {
                            Toast.makeText(requireContext(),
                                    success ? (who + " password reset to default.")
                                            : ("Could not reset " + who + " password."),
                                    Toast.LENGTH_SHORT).show();
                        });
                    });
                })
                .show();
    }

}