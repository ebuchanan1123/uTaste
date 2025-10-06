package com.seg2505.uTaste.activities;

import static com.seg2505.uTaste.activities.AuthenticationActivity.EXTRA_USER_UID;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.ViewDataBinding;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.databinding.ActivityLoggedInBaseBinding;
import com.seg2505.uTaste.utils.MiscUtils;
import com.seg2505.uTaste.utils.UserLaunchNavigationHelper;

/**
 * Base class for activities that require a logged in user
 * and automatically provide a toolbar.
 */
public abstract class LoggedInActivity<VB extends ViewDataBinding> extends BaseActivity {
    protected UserViewModel userViewModel;
    protected VB binding;
    private ActivityLoggedInBaseBinding baseBinding;

    protected NavController navController;

    private static final String KEY_USER_ID = "key_user_id";
    private int currentUserId = -1; // Add a field to store the userId
    private OnBackPressedCallback activityBackCallback;

    /** Subclasses provide their binding inflater */
    protected abstract VB inflateBinding(LayoutInflater inflater);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


//
//        if (findViewById(R.id.nav_host_fragment)== null){
//            throw new Resources.NotFoundException("Main container layout not found. Every subclass of LoggedInActivity must have a main layout with id 'container'.");
//        }
//
//        // TODO update this when adding toolbar.
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.nav_host_fragment), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });

        // Inflate the base layout (with toolbar + content frame)
        baseBinding = ActivityLoggedInBaseBinding.inflate(getLayoutInflater());
        super.setContentView(baseBinding.getRoot());

        // Inflate child layout into the content frame
        binding = inflateBinding(getLayoutInflater());
        baseBinding.contentFrame.addView(binding.getRoot());

        // Handle back button → confirm logout
        // Log.d("myBUG", "adding logged in activity back button handler");
        // getOnBackPressedDispatcher().addCallback(this,
        //         new OnBackPressedCallback(true) {
        //             @Override
        //             public void handleOnBackPressed() {

        //                 // If NavController can go back, let it handle
        //                 if (!navController.popBackStack()) {

        //                     showLogoutConfirmationDialog();

        //                 }



        //         }
        //         }
        // );


        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        if (savedInstanceState != null) {
            Log.i("LoggedInActivity_TAG", "taking userId from savedInstanceState.");
            currentUserId = savedInstanceState.getInt(KEY_USER_ID, -1);
        } else {
            Log.i("LoggedInActivity_TAG", "taking userId from intent.");
            Intent intent = getIntent();
            currentUserId = intent.getIntExtra(EXTRA_USER_UID, -1);
        }

        if (currentUserId == -1) {
            throw new IllegalStateException("currentUserId is not set (LoggedInActivity)");
        }
        userViewModel.setUserIdToObserve(currentUserId);


        binding.setLifecycleOwner(this);




        setupNavigation(); // order matters
        setupToolbar();

        userViewModel.userLiveData.observe(this, user -> {
            if (user != null) {
                baseBinding.profileImage.setImageResource(user.getPfpResId());
                baseBinding.tvName.setText((user.getFullName()));
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        // Save the current userId
        outState.putInt(KEY_USER_ID, currentUserId);
    }

    protected void setupToolbar() {
        Toolbar toolbar = baseBinding.baseToolbar;
        setSupportActionBar(toolbar);

        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(v.getPaddingLeft(), systemBars.top, v.getPaddingRight(), v.getPaddingBottom());

            return insets;
        });


        if (navController != null) {

            baseBinding.profileImageContainerBtn.setOnClickListener(v -> {
                    navController.navigate(R.id.action_global_profileFragment);
                });


            AppBarConfiguration appBarConfig = new AppBarConfiguration.Builder(
                    navController.getGraph())
                    .build();

            // post to make sure the toolbar is ready
            baseBinding.baseToolbar.post(() -> NavigationUI.setupWithNavController(baseBinding.baseToolbar, navController, appBarConfig));

            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                if (destination.getId() == R.id.profileFragment) {
                    baseBinding.profileImageContainerBtn.setVisibility(View.GONE);
                } else {
                    baseBinding.profileImageContainerBtn.setVisibility(View.VISIBLE);
                    baseBinding.profileImageContainerBtn.setAlpha(0f);
                    baseBinding.profileImageContainerBtn.setTranslationX(baseBinding.profileImageContainerBtn.getWidth());
                    baseBinding.profileImageContainerBtn.animate()
                            .translationX(0)
                            .alpha(1f)
                            .setDuration(300)
                            .start();
                }
            });


        }else{
        Log.e("LoggedInActivity_TAG", "setupToolbar: navController is null");
    }


    }

    protected void setupNavigation(){
        NavHostFragment navHostFragment = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }else Log.e("LoggedInActivity_TAG", "setupNavigation: navHostFragment is null");

    }


    private void showLogoutConfirmationDialog() {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Going back will log you out of the app. Are you sure you want to continue?")
                .setPositiveButton("Logout", (dialogInterface, which) -> {
                    dialogInterface.dismiss();
                    UserLaunchNavigationHelper.logout(this);
                })
                .setNegativeButton("Cancel", (dialogInterface, which) -> dialogInterface.dismiss())
                .create();

        dialog.setOnDismissListener(d -> {
            // Re-enable activity back callback after the dialog is dismissed
            if (activityBackCallback != null) {
                activityBackCallback.setEnabled(true);
            }
        });

        dialog.show();
    }
}
