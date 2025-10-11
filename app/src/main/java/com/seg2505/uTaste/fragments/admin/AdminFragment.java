package com.seg2505.uTaste.fragments.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.seg2505.uTaste.R;


import androidx.appcompat.app.AlertDialog;

import android.util.Log;
import android.widget.Button;

import com.seg2505.uTaste.data.AppDatabase;
import com.seg2505.uTaste.utils.UserLaunchNavigationHelper;

/**
 * A fragment representing the Admin home screen.
 * Currently only has the option to delete the database.
 * */
public class AdminFragment extends Fragment {

    //Delete database re-implemented
    private void onDeleteDBClicked() {
        showDeleteDatabaseAlert(() -> {
            final String dbName = AppDatabase.DATABASE_NAME;
            try {
                AppDatabase.destroyInstance();

                boolean deleted = requireContext().deleteDatabase(dbName);
                if (deleted) {
                    Log.i("DatabaseHelper", "Database '" + dbName + "' deleted successfully.");

                    UserLaunchNavigationHelper.logout(requireActivity());

                    requireActivity().finish();
                } else {
                    Log.w("DatabaseHelper", "Failed to delete database '" + dbName + "'. It might not exist.");
                }
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Error deleting database '" + dbName + "'", e);
            }
        });
    }

    //Warning before deleting database
    public void showDeleteDatabaseAlert(Runnable onConfirm) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.AppTheme_Dialog_Rounded);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_delete_db_layout, null);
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



    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_admin_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Button click navigates to waiter list
        View btn = view.findViewById(R.id.btn_manage_waiters);
        if (btn != null) {
            btn.setOnClickListener(v -> {
                NavController nav = NavHostFragment.findNavController(this);
                nav.navigate(R.id.action_adminFragment_to_adminWaitersFragment);
            });
        }
        // Button deletes database (Not sure if still necessary)
        View btnDeleteDb = view.findViewById(R.id.btn_delete_db);
        if (btnDeleteDb == null) {
            android.util.Log.e("AdminFragment", "btn_delete_db not found in this fragment's layout");
            return;
        }

        btnDeleteDb.setEnabled(true);
        btnDeleteDb.setClickable(true);

        btnDeleteDb.setOnClickListener(v -> {
            android.util.Log.d("AdminFragment", "Delete DB button clicked");
            onDeleteDBClicked();
        });
    }

}