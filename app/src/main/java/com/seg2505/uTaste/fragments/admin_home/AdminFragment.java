package com.seg2505.uTaste.fragments.admin_home;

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
import com.seg2505.uTaste.db.UserViewModel;


public class AdminFragment extends Fragment {

    private AdminViewModel mViewModel;
    private UserViewModel userViewModel;
    private FragmentAdminHomeBinding binding;

    public static AdminFragment newInstance() {
        return new AdminFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewModel = new ViewModelProvider(this).get(AdminViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);


    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_admin_home, container, false);

        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setUserVm(userViewModel);
        Log.d("AdminActivity", userViewModel.userLiveData.getValue().toString());
        userViewModel.userLiveData.observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                Log.d("AdminActivity", user.getEmail());
            }else{
                Log.e("AdminActivity", "User is null");
            }
        });

        // TODO fix userViewModel.userLiveData.getValue() NULL

        return binding.getRoot();
    }

}