package com.seg2505.uTaste.fragments.waiter;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.databinding.FragmentWaiterHomeBinding;
import com.seg2505.uTaste.data.UserViewModel;

/**
 * A fragment for the Waiter home screen
 */
public class WaiterFragment extends Fragment {

    private WaiterViewModel waiterViewModel;
    private UserViewModel userViewModel;
    private FragmentWaiterHomeBinding binding;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        waiterViewModel = new ViewModelProvider(requireActivity()).get(WaiterViewModel.class);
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

        // View Menu
        binding.cardViewRecipes.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_waiterFragment_to_waiterRecipesFragment)
        );

        // Record Sale
        binding.cardRecordSale.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_waiterFragment_to_recordSaleFragment)
        );

        // Sales Report
        binding.cardSalesReport.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_waiterFragment_to_salesReportFragment)
        );
    }
}