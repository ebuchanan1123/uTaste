package com.seg2505.uTaste.fragments.profile;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.databinding.FragmentChangePasswordBinding;

/**
 * Fragment for changing user password
 * Implements all password validation and uses User.changePassword() method
 */
public class ChangePasswordFragment extends Fragment {

    private FragmentChangePasswordBinding binding;
    private UserViewModel userViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_change_password, container, false);

        // Get UserViewModel from Activity scope
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
        binding.setLifecycleOwner(getViewLifecycleOwner());

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Force to start empty
        binding.letCurrentPassword.setText("");
        binding.letNewPassword.setText("");
        binding.letConfirmPassword.setText("");

        setupPasswordValidation();
        setupButtons();
        setupEnterKeySubmit();
        setupMenu();
    }

    /**
     * Show requirement message only when password is invalid
     */
    private void setupPasswordValidation() {
        binding.letNewPassword.getInputEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0 && s.length() < 6) {
                    binding.tvPasswordRequirement.setVisibility(View.VISIBLE);
                } else {
                    binding.tvPasswordRequirement.setVisibility(View.GONE);
                }
            }
        });
    }

    /**
     * Pressing Enter in last field submits the form
     */
    private void setupEnterKeySubmit() {
        binding.letConfirmPassword.getInputEditText().setOnEditorActionListener(
                (v, actionId, event) -> {
                    if (actionId == EditorInfo.IME_ACTION_DONE) {
                        binding.btnChangePassword.performClick();
                        return true;
                    }
                    return false;
                }
        );
    }

    private void setupButtons() {
        binding.btnChangePassword.setOnClickListener(v -> onChangePasswordClicked());
        binding.btnCancel.setOnClickListener(v -> navigateBack());
    }

    private void onChangePasswordClicked() {
        String currentPassword = binding.letCurrentPassword.getText();
        String newPassword = binding.letNewPassword.getText();
        String confirmPassword = binding.letConfirmPassword.getText();

        // Basic empty validation
        if (currentPassword.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter your current password", Toast.LENGTH_SHORT).show();
            binding.letCurrentPassword.getInputEditText().requestFocus();
            return;
        }

        if (newPassword.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter a new password", Toast.LENGTH_SHORT).show();
            binding.letNewPassword.getInputEditText().requestFocus();
            return;
        }

        if (confirmPassword.isEmpty()) {
            Toast.makeText(requireContext(), "Please confirm your new password", Toast.LENGTH_SHORT).show();
            binding.letConfirmPassword.getInputEditText().requestFocus();
            return;
        }

        // Get user from ViewModel
        User user = userViewModel.userLiveData.getValue();
        if (user == null) {
            Toast.makeText(requireContext(), "Please wait, loading user data...", Toast.LENGTH_SHORT).show();
            return;
        }

        // Disable button during processing
        binding.btnChangePassword.setEnabled(false);

        try {
            // Call changePassword on User
            user.changePassword(currentPassword, newPassword, confirmPassword);

            // Update via ViewModel
            userViewModel.updateUser(user);

            Log.i("ChangePasswordFragment", "Password changed successfully for user: " + user.getEmail());

            Toast.makeText(requireContext(), "Password changed successfully", Toast.LENGTH_SHORT).show();
            navigateBack();

        } catch (IllegalArgumentException e) {
            // Handle validation errors from User.changePassword()
            Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
            binding.btnChangePassword.setEnabled(true);

            // Appropriate field based on error
            if (e.getMessage().contains("Current password")) {
                binding.letCurrentPassword.setText("");
                binding.letCurrentPassword.getInputEditText().requestFocus();
            } else if (e.getMessage().contains("do not match")) {
                binding.letConfirmPassword.getInputEditText().requestFocus();
            } else if (e.getMessage().contains("at least 6")) {
                binding.letNewPassword.getInputEditText().requestFocus();
            } else if (e.getMessage().contains("different from current")) {
                binding.letNewPassword.getInputEditText().requestFocus();
            }
        }
    }

    /**
     * Navigate back using NavController
     */
    private void navigateBack() {
        NavController navController = Navigation.findNavController(requireView());
        navController.popBackStack();
    }

    /**
     * Setup the toolbar menu to handle the up button
     */
    private void setupMenu() {
        MenuHost menuHost = requireActivity();

        menuHost.addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull android.view.Menu menu, @NonNull android.view.MenuInflater menuInflater) {
                // No menu items needed
            }

            @Override
            public boolean onMenuItemSelected(@NonNull android.view.MenuItem menuItem) {
                if (menuItem.getItemId() == android.R.id.home) {
                    navigateBack();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner());
    }
}