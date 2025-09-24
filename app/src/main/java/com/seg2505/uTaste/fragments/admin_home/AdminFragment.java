package com.seg2505.uTaste.fragments.admin_home;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.activities.LauncherActivity;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.databinding.FragmentAdminHomeBinding;
import com.seg2505.uTaste.data.AppDatabase;
import com.seg2505.uTaste.data.UserViewModel;

import java.util.Objects;
import java.util.function.Consumer;


public class AdminFragment extends Fragment {

//    private AdminViewModel mViewModel;
    private UserViewModel userViewModel;
    private FragmentAdminHomeBinding binding;

    public static AdminFragment newInstance() {
        return new AdminFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        mViewModel = new ViewModelProvider(this).get(AdminViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_admin_home, container, false);

        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setUserVm(userViewModel);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnDeleteDb.setOnClickListener(v->{
                onDeleteDBClicked();
            }
        );

        bindEditTextToUser(binding.etFirstName, user -> user.setFirstName(binding.etFirstName.getText().toString()));
        bindEditTextToUser(binding.etLastName,  user -> user.setLastName(binding.etLastName.getText().toString()));
        bindEditTextToUser(binding.etEmail,     user -> user.setEmail(binding.etEmail.getText().toString()));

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

    private void bindEditTextToUser(EditText editText, Consumer<User> fieldSetter) { // using a lambda!
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                User user = userViewModel.userLiveData.getValue();
                if (user != null) {
                    fieldSetter.accept(user);  // pass the user dynamically
                    userViewModel.updateUser(user);
                }
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });
    }



}