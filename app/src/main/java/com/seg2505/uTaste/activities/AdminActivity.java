package com.seg2505.uTaste.activities;

import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.NonNull;

import com.seg2505.uTaste.databinding.ActivityAdminBinding;

/**
 * Subclass of LoggedInActivity to provide the appropriate Admin layout.
 * (Currently mainly for organizational purposes)
 * Uses the NavHost in activity_admin.xml. No manual fragment transactions.
 */
public class AdminActivity extends LoggedInActivity<ActivityAdminBinding> {

    @NonNull
    @Override
    protected ActivityAdminBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityAdminBinding.inflate(inflater);
    }
}

}