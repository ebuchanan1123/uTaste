package com.seg2505.uTaste.fragments.waiter;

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
import com.seg2505.uTaste.databinding.FragmentWaiterHomeBinding;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.fragments.profile.ProfileFragment;


public class WaiterFragment extends Fragment {

    private WaiterViewModel mViewModel;
    private UserViewModel userViewModel;
    private FragmentWaiterHomeBinding binding;

    public static WaiterFragment newInstance() {
        return new WaiterFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(WaiterViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_waiter_home, container, false);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setUserVm(userViewModel);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnTmpProfile.setOnClickListener(v-> requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, ProfileFragment.newInstance())
                .addToBackStack(null)
                .commit());
    }
}