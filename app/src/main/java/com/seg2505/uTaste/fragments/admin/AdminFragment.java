package com.seg2505.uTaste.fragments.admin;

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

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.databinding.FragmentAdminHomeBinding;
import com.seg2505.uTaste.data.AppDatabase;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.fragments.profile.ProfileFragment;
import com.seg2505.uTaste.utils.UserLaunchNavigationHelper;


public class AdminFragment extends Fragment {

//    private AdminViewModel mViewModel;
    private UserViewModel userViewModel;
    private FragmentAdminHomeBinding binding;

    public static AdminFragment newInstance() {
        return new AdminFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        mViewModel = new ViewModelProvider(this).get(AdminViewModel.class);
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

        binding.btnTmpProfile.setOnClickListener(v-> requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, ProfileFragment.newInstance())
                .addToBackStack(null)
                .commit());

    }

    private void onDeleteDBClicked() {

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
    }




}