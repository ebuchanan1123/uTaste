// com/seg2505/uTaste/activities/AdminActivity.java
package com.seg2505.uTaste.activities;

import android.view.LayoutInflater;

import androidx.annotation.NonNull;

import com.seg2505.uTaste.databinding.ActivityAdminBinding;

/**
 * Uses the NavHost in activity_admin.xml. No manual fragment transactions.
 */
public class AdminActivity extends LoggedInActivity<ActivityAdminBinding> {

    // CHANGED: match LoggedInActivity's abstract method signature exactly.
    @NonNull
    @Override
    protected ActivityAdminBinding inflateBinding(@NonNull LayoutInflater inflater) {
        // CHANGED: use the inflater parameter (not getLayoutInflater()).
        return ActivityAdminBinding.inflate(inflater);
    }

    // CHANGED: no need to override onCreate() unless you have extra logic.
    // LoggedInActivity will call inflateBinding(...) and set the content view.
}
