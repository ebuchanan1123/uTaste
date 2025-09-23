package com.seg2505.uTaste.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.LayoutInflater;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.databinding.ActivityChefBinding;
import com.seg2505.uTaste.fragments.chef_home.ChefFragment;

public class ChefActivity extends LoggedInActivity<ActivityChefBinding> {

    @Override
    protected ActivityChefBinding inflateBinding(LayoutInflater inflater) {
        return ActivityChefBinding.inflate(inflater);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, ChefFragment.newInstance())
                    .commitNow();
        }
    }
}