package com.seg2505.uTaste.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.activities.LauncherActivity;
import com.seg2505.uTaste.custom.LabeledEditText;
import com.seg2505.uTaste.data.AppDatabase;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.databinding.FragmentProfileBinding;


import java.util.function.Consumer;


public class ProfileFragment extends Fragment {


    private UserViewModel userViewModel;
    private FragmentProfileBinding binding;

    public static ProfileFragment newInstance() {
        return new ProfileFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_profile, container, false);

        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setUserVm(userViewModel);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

//        binding.btnDeleteDb.setOnClickListener(v->{
//                onDeleteDBClicked();
//            }
//        );
//
        bindLabeledEditTextToUser(binding.letFirstName, user -> user.setFirstName(binding.letFirstName.getText()));
        bindLabeledEditTextToUser(binding.letLastName,  user -> user.setLastName(binding.letLastName.getText()));
        bindLabeledEditTextToUser(binding.letEmail,     user -> user.setEmail(binding.letEmail.getText()));

    }

    private void onDeleteDBClicked() {

        String dbName = AppDatabase.DATABASE_NAME;
        try {

            AppDatabase.destroyInstance();

            if (requireContext().deleteDatabase(dbName)) {

                Log.i("DatabaseHelper", "Database '" + dbName + "' deleted successfully.");

                Intent intent = new Intent(requireContext(), LauncherActivity.class); // TODO this might not be the right way
                startActivity(intent);
                requireActivity().finish();

            } else {
                Log.w("DatabaseHelper", "Failed to delete database '" + dbName + "'. It might not exist.");
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error deleting database '" + dbName + "'", e);
        }
    }

    private void bindLabeledEditTextToUser(LabeledEditText let, Consumer<User> setter) {
        let.getEditText().addTextChangedListener(new TextWatcher() {
            @Override public void afterTextChanged(Editable s) {

                User user = userViewModel.userLiveData.getValue();
                if (user != null) {
                    setter.accept(user);  // pass the user dynamically
                    userViewModel.updateUser(user);
                }
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });
    }




}