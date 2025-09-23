package com.seg2505.uTaste.activities;


import static com.seg2505.uTaste.activities.AuthenticationActivity.EXTRA_USER_UID;

import android.content.Intent;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;

import androidx.databinding.ViewDataBinding;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewbinding.ViewBinding;

import com.seg2505.uTaste.db.UserViewModel;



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

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        Intent intent = getIntent();
        int userId = intent.getIntExtra(EXTRA_USER_UID, -1);
        if(userId == -1){
            throw new RuntimeException("No user id provided in Extra.");
        }

        userViewModel.setUserIdToObserve(userId);

        binding.setLifecycleOwner(this);

//        userViewModel.userLiveData.observe(this, user -> {
//            if (user != null) {
//                user.setFirstName("HAHAHAHAH"); // TODO
//                userViewModel.updateUser(user);
//            }
//        });
    }
}
