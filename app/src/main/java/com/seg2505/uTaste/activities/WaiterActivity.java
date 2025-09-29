package com.seg2505.uTaste.activities;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;

import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.databinding.ActivityWaiterBinding;
import com.seg2505.uTaste.fragments.waiter.WaiterFragment;

public class WaiterActivity extends LoggedInActivity<ActivityWaiterBinding> {

    NavController navController;

    @Override
    protected ActivityWaiterBinding inflateBinding(LayoutInflater inflater) {
        return ActivityWaiterBinding.inflate(inflater);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

//        if (savedInstanceState == null) {
//            getSupportFragmentManager().beginTransaction()
//                    .replace(R.id.container, WaiterFragment.newInstance())
//                    .commitNow();
//        }
    }

    @Override
    protected void setupNavigation() {
        NavHostFragment navHostFragment = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
        }else Log.e("AdminActivity_TAG", "setupNavigation: navHostFragment is null");
    }

    @Override
    protected NavController getNavController() {
        return navController;
    }
}