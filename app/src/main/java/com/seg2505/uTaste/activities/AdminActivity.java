package com.seg2505.uTaste.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import com.seg2505.uTaste.databinding.ActivityAdminBinding;

/**
 * Subclass of LoggedInActivity to provide the appropriate Admin layout.
 * (Currently mainly for organizational purposes)
 */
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