package com.seg2505.uTaste.fragments.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.seg2505.uTaste.R; // <-- ensure this import is present

public class AdminFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // CHANGED: inflate the correct layout name
        return inflater.inflate(R.layout.fragment_admin_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Button click → navigate to waiters list
        View btn = view.findViewById(R.id.btn_manage_waiters);
        if (btn != null) {
            // You can keep the anonymous class or use a lambda; both work.
            btn.setOnClickListener(v -> {
                NavController nav = NavHostFragment.findNavController(this);
                nav.navigate(R.id.action_adminFragment_to_adminWaitersFragment);
            });
        }
    }
}
