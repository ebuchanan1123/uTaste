package com.seg2505.uTaste.activities;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;


import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.databinding.ActivityAdminBinding;
import com.seg2505.uTaste.fragments.admin.AdminFragment;

public class AdminActivity extends LoggedInActivity<ActivityAdminBinding> {

    @Override
    protected ActivityAdminBinding inflateBinding(LayoutInflater inflater) {
        return ActivityAdminBinding.inflate(inflater); // provide the correct layout
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


    }

}