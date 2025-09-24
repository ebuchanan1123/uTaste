package com.seg2505.uTaste.fragments.chef_home;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.databinding.FragmentChefHomeBinding;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.fragments.admin_home.AdminViewModel;

public class ChefFragment extends Fragment {

    private AdminViewModel mViewModel;
    private UserViewModel userViewModel;
    private FragmentChefHomeBinding binding;

    public static ChefFragment newInstance() {
        return new ChefFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(AdminViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_chef_home, container, false);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setUserVm(userViewModel);
        return binding.getRoot();
    }

}