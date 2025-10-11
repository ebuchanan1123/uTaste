package com.seg2505.uTaste.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import com.seg2505.uTaste.databinding.ActivityChefBinding;

/**
 * Subclass of LoggedInActivity to provide the appropriate Chef layout.
 * (Currently mainly for organizational purposes)
 */
public class ChefActivity extends LoggedInActivity<ActivityChefBinding> {
    @Override
    protected ActivityChefBinding inflateBinding(LayoutInflater inflater) {
        return ActivityChefBinding.inflate(inflater); // provide the correct layout
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

}