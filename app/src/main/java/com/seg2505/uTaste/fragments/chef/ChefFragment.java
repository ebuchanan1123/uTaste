package com.seg2505.uTaste.fragments.chef;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.databinding.FragmentChefHomeBinding;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.fragments.admin.AdminViewModel;
import com.seg2505.uTaste.fragments.profile.ProfileFragment;

public class ChefFragment extends Fragment {

//    private AdminViewModel mViewModel; // TODO this might be needed later
    private UserViewModel userViewModel;
    private FragmentChefHomeBinding binding;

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
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_chef_home, container, false);
        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setUserVm(userViewModel);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.cardRecipes.setOnClickListener(v ->
                Toast.makeText(requireContext(), "My Recipes - Coming Soon!", Toast.LENGTH_SHORT).show()
        );

        // Add Recipe
        binding.cardAddRecipe.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Add Recipe - Not Implemented Yet!", Toast.LENGTH_SHORT).show()
        );

        // Ingredients
        binding.cardIngredients.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Ingredients - Not Implemented Yet!", Toast.LENGTH_SHORT).show()
        );

        // Nutrition
        binding.cardNutrition.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Nutrition - Not Implemented Yet!", Toast.LENGTH_SHORT).show()
        );

    }
}




