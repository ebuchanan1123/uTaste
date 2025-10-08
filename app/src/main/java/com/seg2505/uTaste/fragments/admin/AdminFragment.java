package com.seg2505.uTaste.fragments.admin;

import androidx.appcompat.app.AlertDialog;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.databinding.FragmentAdminHomeBinding;
import com.seg2505.uTaste.data.AppDatabase;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.utils.UserLaunchNavigationHelper;

/**
 * A fragment representing the Admin home screen.
 * Currently only has the option to delete the database.
 * */
public class AdminFragment extends Fragment {

//    private AdminViewModel mViewModel; // TODO this might be needed later
    private UserViewModel userViewModel;
    private FragmentAdminHomeBinding binding;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        mViewModel = new ViewModelProvider(this).get(AdminViewModel.class); // TODO this might be needed later
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_admin_home, container, false);

        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setUserVm(userViewModel);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnDeleteDb.setOnClickListener(v-> onDeleteDBClicked()
        );

    }

    private void onDeleteDBClicked() {

        showDeleteDatabaseAlert(() -> {
            String dbName = AppDatabase.DATABASE_NAME;
            try {

                AppDatabase.destroyInstance();

                if (requireContext().deleteDatabase(dbName)) {

                    Log.i("DatabaseHelper", "Database '" + dbName + "' deleted successfully.");

                    UserLaunchNavigationHelper.logout(requireContext());
                    requireActivity().finish();

                } else {
                    Log.w("DatabaseHelper", "Failed to delete database '" + dbName + "'. It might not exist.");
                }
            } catch (Exception e) {
                Log.e("DatabaseHelper", "Error deleting database '" + dbName + "'", e);
            }
        });
    }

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


}