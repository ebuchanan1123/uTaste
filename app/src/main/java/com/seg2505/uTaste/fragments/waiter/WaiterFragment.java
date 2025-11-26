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
import android.widget.Toast;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.databinding.FragmentWaiterHomeBinding;
import com.seg2505.uTaste.data.UserViewModel;

/**
 * A fragment representing the Waiter home screen.
 */
public class WaiterFragment extends Fragment {

//    private WaiterViewModel mViewModel; // TODO maybe we need this later
    private UserViewModel userViewModel;
    private FragmentWaiterHomeBinding binding;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        mViewModel = new ViewModelProvider(this).get(WaiterViewModel.class); // TODO maybe we want this later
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
                Toast.makeText(requireContext(), "Record Sale - Not Implemented Yet!", Toast.LENGTH_SHORT).show()
        );

        // Sales Report
        binding.cardSalesReport.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Sales Report - Not Implemented Yet!", Toast.LENGTH_SHORT).show()
        );

    }
}