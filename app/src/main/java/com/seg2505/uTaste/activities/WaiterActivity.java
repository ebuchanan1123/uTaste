package com.seg2505.uTaste.activities;

import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.appcompat.app.AppCompatActivity;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.databinding.ActivityWaiterBinding;
import com.seg2505.uTaste.fragments.waiter_home.WaiterFragment;

public class WaiterActivity extends LoggedInActivity<ActivityWaiterBinding> {

    @Override
    protected ActivityWaiterBinding inflateBinding(LayoutInflater inflater) {
        return ActivityWaiterBinding.inflate(inflater);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, WaiterFragment.newInstance())
                    .commitNow();
        }
    }
}