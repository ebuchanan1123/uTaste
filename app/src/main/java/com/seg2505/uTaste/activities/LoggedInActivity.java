package com.seg2505.uTaste.activities;


import static com.seg2505.uTaste.activities.AuthenticationActivity.EXTRA_USER_UID;

import android.content.Intent;

import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.ViewDataBinding;
import androidx.lifecycle.ViewModelProvider;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.utils.UserLaunchNavigationHelper;



/**
 * Base class for activities that require a logged in user.
 * */
public abstract class LoggedInActivity<VB extends ViewDataBinding> extends BaseActivity {
    protected UserViewModel userViewModel;
    protected VB binding;

    protected abstract VB inflateBinding(LayoutInflater inflater);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = inflateBinding(getLayoutInflater());
        setContentView(binding.getRoot());

        if (findViewById(R.id.container)== null){
            throw new Resources.NotFoundException("Main container layout not found. Every subclass of LoggedInActivity must have a main layout with id 'container'.");
        }

        // TODO update this when adding toolbar.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        Intent intent = getIntent();
        int userId = intent.getIntExtra(EXTRA_USER_UID, -1);
        if(userId == -1){
            throw new RuntimeException("No user id provided in Extra.");
        }

        userViewModel.setUserIdToObserve(userId);

        binding.setLifecycleOwner(this);

        // Making sure the user actually meant to log out.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

                if (getSupportFragmentManager().getBackStackEntryCount() == 0) { // If its the last activity (nothing to go back to)
                    showLogoutConfirmationDialog();
                } else {
                    // Disable this callback temporarily and let the default behavior handle it
                    // Basically without it, it would loop since it would get called again when back is pressed
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                    setEnabled(true);
                }
            }
        });

    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Going back will log you out of the app. Are you sure you want to continue?")
                .setPositiveButton("Logout", (dialog, which) -> UserLaunchNavigationHelper.logout(this))
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }


}
