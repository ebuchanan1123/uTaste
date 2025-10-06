package com.seg2505.uTaste.activities;

import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Toast;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.AppDatabase;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.databinding.ActivityChangePasswordBinding;
import com.seg2505.uTaste.utils.Security;

import java.util.concurrent.Executors;

public class ChangePasswordActivity extends BaseActivity {

    public static final String EXTRA_USER_UID = "userUid";
    private static final int MIN_PASSWORD_LENGTH = 6;

    private ActivityChangePasswordBinding binding;
    private UserViewModel userViewModel;
    private User currentUser; // Stocker l'utilisateur ici

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = DataBindingUtil.setContentView(this, R.layout.activity_change_password);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        // Get user ID from intent
        int userId = getIntent().getIntExtra(EXTRA_USER_UID, -1);
        if (userId == -1) {
            Toast.makeText(this, "Error: No user specified", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userViewModel.setUserIdToObserve(userId);
        binding.setUserVm(userViewModel);
        binding.setLifecycleOwner(this);

        // Observer le LiveData pour stocker l'utilisateur
        userViewModel.userLiveData.observe(this, user -> {
            if (user != null) {
                currentUser = user;
                Log.i("ChangePasswordActivity", "User loaded: " + user.getEmail());
            }
        });

        setupPasswordFields();
        setupButtons();
    }

    private void setupPasswordFields() {
        binding.letCurrentPassword.getInputEditText().setInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        binding.letNewPassword.getInputEditText().setInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        binding.letConfirmPassword.getInputEditText().setInputType(
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
    }

    private void setupButtons() {
        binding.btnChangePassword.setOnClickListener(v -> onChangePasswordClicked());
        binding.btnCancel.setOnClickListener(v -> finish());
    }

    private void onChangePasswordClicked() {
        String currentPassword = binding.letCurrentPassword.getText();
        String newPassword = binding.letNewPassword.getText();
        String confirmPassword = binding.letConfirmPassword.getText();

        // Vérifier que l'utilisateur est chargé
        if (currentUser == null) {
            Toast.makeText(this, "Please wait, loading user data...", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation
        if (!validateInputs(currentPassword, newPassword, confirmPassword)) {
            return;
        }

        verifyAndChangePassword(currentUser, currentPassword, newPassword);
    }

    private boolean validateInputs(String currentPassword, String newPassword, String confirmPassword) {
        if (currentPassword.isEmpty()) {
            Toast.makeText(this, "Please enter your current password", Toast.LENGTH_SHORT).show();
            binding.letCurrentPassword.getInputEditText().requestFocus();
            return false;
        }

        if (newPassword.isEmpty()) {
            Toast.makeText(this, "Please enter a new password", Toast.LENGTH_SHORT).show();
            binding.letNewPassword.getInputEditText().requestFocus();
            return false;
        }

        if (confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please confirm your new password", Toast.LENGTH_SHORT).show();
            binding.letConfirmPassword.getInputEditText().requestFocus();
            return false;
        }

        if (newPassword.length() < MIN_PASSWORD_LENGTH) {
            Toast.makeText(this, "Password must be at least " + MIN_PASSWORD_LENGTH + " characters",
                    Toast.LENGTH_SHORT).show();
            binding.letNewPassword.getInputEditText().requestFocus();
            return false;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "New passwords do not match", Toast.LENGTH_SHORT).show();
            binding.letConfirmPassword.getInputEditText().requestFocus();
            return false;
        }

        if (currentPassword.equals(newPassword)) {
            Toast.makeText(this, "New password must be different from current password",
                    Toast.LENGTH_SHORT).show();
            binding.letNewPassword.getInputEditText().requestFocus();
            return false;
        }

        return true;
    }

    private void verifyAndChangePassword(User user, String currentPassword, String newPassword) {
        binding.btnChangePassword.setEnabled(false);

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                boolean isCurrentPasswordValid = Security.verifyPassword(
                        currentPassword,
                        user.getPasswordHash(),
                        user.getSalt()
                );

                if (!isCurrentPasswordValid) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show();
                        binding.letCurrentPassword.setText("");
                        binding.letCurrentPassword.getInputEditText().requestFocus();
                        binding.btnChangePassword.setEnabled(true);
                    });
                    return;
                }

                String newSalt = Security.generateSalt();
                String newPasswordHash = Security.hashPassword(newPassword, newSalt);

                AppDatabase db = AppDatabase.getDatabase(this);
                user.setSalt(newSalt);
                user.setPasswordHash(newPasswordHash);
                db.userDao().update(user);

                Log.i("ChangePasswordActivity", "Password changed successfully for user: " + user.getEmail());

                runOnUiThread(() -> {
                    Toast.makeText(this, "Password changed successfully", Toast.LENGTH_SHORT).show();
                    finish();
                });

            } catch (Exception e) {
                Log.e("ChangePasswordActivity", "Error changing password", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error changing password. Please try again.",
                            Toast.LENGTH_SHORT).show();
                    binding.btnChangePassword.setEnabled(true);
                });
            }
        });
    }
}