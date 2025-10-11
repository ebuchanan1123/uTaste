package com.seg2505.uTaste.activities;

import static com.seg2505.uTaste.activities.AuthenticationActivity.EXTRA_USER_UID;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
    private AppBarConfiguration appBarConfiguration;


    private static final String KEY_USER_ID = "key_user_id";
    private int currentUserId = -1; // Add a field to store the userId

    /**
     * The subclasses will provide their binding inflater (their layout)
     * */
    protected abstract VB inflateBinding(LayoutInflater inflater);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // TODO implement handle back pressed to confirm logout.

        // Inflate the base layout (with toolbar + content frame)
        baseBinding = ActivityLoggedInBaseBinding.inflate(getLayoutInflater());
        super.setContentView(baseBinding.getRoot());

        // Inflate child layout into the content frame
        binding = inflateBinding(getLayoutInflater());
        baseBinding.contentFrame.addView(binding.getRoot());


        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        //TODO is this the right way / is this needed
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
    protected void onPostCreate(@Nullable Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);

        // Find the NavController hosted in each role activity layout (activity_admin/chef/waiter.xml)
        NavHostFragment host = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);   // <-- this id is in activity_admin.xml etc.
        if (host != null) {
            navController = host.getNavController();

            // Make only the graph's startDestination a top-level destination so other screens show a back arrow
            int startDestId = navController.getGraph().getStartDestinationId();
            appBarConfiguration = new AppBarConfiguration.Builder(startDestId).build();

            // This wires the toolbar title + back arrow to the NavController
            NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        // Save the current userId
        outState.putInt(KEY_USER_ID, currentUserId); // for when the activity is recreated
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

    }
    @Override
    public boolean onSupportNavigateUp() {
        return navController != null
                && NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }


    /**
     * Sets up the toolbar with navigation and profile button.
     */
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

            NavigationUI.setupActionBarWithNavController(this, navController);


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

    /**
     * Sets up navController.
     * */
    protected void setupNavigation(){
        NavHostFragment navHostFragment = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }else Log.e("LoggedInActivity_TAG", "setupNavigation: navHostFragment is null");

    }

    /**
     * Shows a confirmation dialog before logging out the user.
     * TODO re-implement this
     */
    private void showLogoutConfirmationDialog() { // TODO re-implement this
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Going back will log you out of the app. Are you sure you want to continue?")
                .setPositiveButton("Logout", (dialogInterface, which) -> {
                    dialogInterface.dismiss();
                    UserLaunchNavigationHelper.logout(this);
                })
                .setNegativeButton("Cancel", (dialogInterface, which) -> dialogInterface.dismiss())
                .create();

        dialog.show();
    }

}
