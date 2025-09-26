package com.seg2505.uTaste.activities;


import static com.seg2505.uTaste.activities.AuthenticationActivity.EXTRA_USER_UID;

import android.content.Intent;

import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.ViewDataBinding;
import androidx.lifecycle.ViewModelProvider;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.UserViewModel;



/**
 * Base class for activities that require a logged in user.
 *
 * */
public abstract class LoggedInActivity<VB extends ViewDataBinding> extends BaseActivity {
    protected UserViewModel userViewModel;
    protected VB binding;

    // Inflate binding method returns VB (DataBinding)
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


    }
}
