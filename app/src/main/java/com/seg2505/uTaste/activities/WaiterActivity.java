package com.seg2505.uTaste.activities;

import android.os.Bundle;
import android.view.LayoutInflater;

import com.seg2505.uTaste.databinding.ActivityWaiterBinding;

/**
 * Subclass of LoggedInActivity to provide the appropriate Waiter layout.
 * (Currently mainly for organizational purposes)
 */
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