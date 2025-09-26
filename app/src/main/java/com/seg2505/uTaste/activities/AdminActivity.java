package com.seg2505.uTaste.activities;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;


import com.seg2505.uTaste.R;
import com.seg2505.uTaste.databinding.ActivityAdminBinding;
import com.seg2505.uTaste.fragments.ProfileFragment;
import com.seg2505.uTaste.fragments.admin_home.AdminFragment;

public class AdminActivity extends LoggedInActivity<ActivityAdminBinding> {

    @Override
    protected ActivityAdminBinding inflateBinding(LayoutInflater inflater) {
        return ActivityAdminBinding.inflate(inflater);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, ProfileFragment.newInstance())
                    .commitNow();
        }




    }
}