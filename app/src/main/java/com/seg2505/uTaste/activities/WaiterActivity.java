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
    @Override
    protected ActivityWaiterBinding inflateBinding(LayoutInflater inflater) {
        return ActivityWaiterBinding.inflate(inflater); // provide the correct layout
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }


}