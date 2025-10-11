// com/seg2505/uTaste/activities/AdminActivity.java
package com.seg2505.uTaste.activities;

import android.view.LayoutInflater;

import androidx.annotation.NonNull;

import com.seg2505.uTaste.databinding.ActivityAdminBinding;

/**
 * Uses the NavHost in activity_admin.xml. No manual fragment transactions.
 */
public class AdminActivity extends LoggedInActivity<ActivityAdminBinding> {

    @NonNull
    @Override
    protected ActivityAdminBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityAdminBinding.inflate(inflater);
    }
}
