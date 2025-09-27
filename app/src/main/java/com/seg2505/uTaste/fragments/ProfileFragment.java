package com.seg2505.uTaste.fragments;

import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;


import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import static com.seg2505.uTaste.fragments.ProfileViewModel.EMAIL_INDEX;
import static com.seg2505.uTaste.fragments.ProfileViewModel.FIRST_NAME_INDEX;
import static com.seg2505.uTaste.fragments.ProfileViewModel.LAST_NAME_INDEX;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModelProvider;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.databinding.FragmentProfileBinding;


import java.util.Objects;
import java.util.function.Function;

public class ProfileFragment extends Fragment {
    private ProfileViewModel profileViewModel;
    private UserViewModel userViewModel;
    private FragmentProfileBinding binding;

    OnBackPressedCallback onBackPressedCallback;

    public static ProfileFragment newInstance() {
        return new ProfileFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_profile, container, false);

        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setProfileVm(profileViewModel);
        binding.setUserVm(userViewModel);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        onBackPressedCallback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                attemptExit();
            }
        };

        requireActivity().getOnBackPressedDispatcher().addCallback(
                getViewLifecycleOwner(), onBackPressedCallback
        );


        binding.btnRevert.setOnClickListener(v->{
            revertChanges();
        });

        binding.btnEditPassword.setOnClickListener(v->{
            editPwd();
        });


        // init the profile fields from the user
        // only set the, if empty which is only when the fragment is created for the first time
        userViewModel.userLiveData.observe(getViewLifecycleOwner(), user -> {
            if (user != null) {

                binding.profileImage.setImageResource(user.getPfpResId());

                if (Objects.equals(profileViewModel.firstName.getValue(), "")) {
                    profileViewModel.firstName.setValue(user.getFirstName());
                }
                if (Objects.equals(profileViewModel.lastName.getValue(), "")) {
                    profileViewModel.lastName.setValue(user.getLastName());
                }
                if (Objects.equals(profileViewModel.email.getValue(), "")) {
                    profileViewModel.email.setValue(user.getEmail());
                }

            }
        });

        // Determine if we should display the apply button
        profileViewModel.hasAnyChanges.observe(
                getViewLifecycleOwner(),
                hasChanges -> {
                    if (hasChanges) {
                        binding.btnApplyLayoutContainer.setVisibility(VISIBLE);
                    } else {
                        binding.btnApplyLayoutContainer.setVisibility(GONE);
                    }
                }
        );

        // Apply button click listener
        binding.btnApplyLayoutBtn.setOnClickListener(v->{
            applyChanges();
        });

        // This is to be able to temporary save the edits to the profile view
        // and to be able to know what has changed.

        addProfileFieldTextWatcher(
                binding.letFirstName.getEditText(),
                profileViewModel.firstName,
                FIRST_NAME_INDEX,
                User::getFirstName
        );
        addProfileFieldTextWatcher(
                binding.letLastName.getEditText(),
                profileViewModel.lastName,
                LAST_NAME_INDEX,
                User::getLastName
        );
        // TODO email must be unique
        addProfileFieldTextWatcher(
                binding.letEmail.getEditText(),
                profileViewModel.email,
                EMAIL_INDEX,
                User::getEmail
        );


    }

    private void attemptExit() {
        if (Boolean.TRUE.equals(profileViewModel.hasAnyChanges.getValue())) {
            showConfirmDialog();
        } else {
            requireActivity().finish();
        }
    }


    private void showConfirmDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Discard changes?")
                .setMessage("You have unsaved changes. Do you want to save or discard?")
                .setPositiveButton("Save", (d, w) -> {
                    applyChanges();
//                    onBackPressedCallback.setEnabled(false);
                    requireActivity().finish();

                })
                .setNegativeButton("Discard", (d, w) -> {
//                    onBackPressedCallback.setEnabled(false);
                    requireActivity().finish();

                })
                .setNeutralButton("Cancel",null)
                .show();
    }

    private void revertChanges() {

        User user = userViewModel.userLiveData.getValue();

        if (user != null) {
            profileViewModel.firstName.setValue(user.getFirstName());
            profileViewModel.lastName.setValue(user.getLastName());
            profileViewModel.email.setValue(user.getEmail());
            profileViewModel.resetChanges();
        }

    }

    private void editPwd() {
        Toast.makeText(getContext(), "Not Implemented!", Toast.LENGTH_SHORT).show();
        // TODO we could use a dialog fragment for this.
    }

    /**
     * Generic method to add a text watcher to a profile field
     * and update the proper field in the view model
     * sets the changed flag in the view model
     * */
    private void addProfileFieldTextWatcher(
            EditText editText,
            MutableLiveData<String> profileFieldLiveData,
            int fieldIndex,
            Function<User, String> originalValueExtractor) {

        editText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String newValue = s.toString();
                profileFieldLiveData.setValue(newValue);

                User currentUser = userViewModel.userLiveData.getValue();
                if (currentUser != null) {
                    String originalValue = originalValueExtractor.apply(currentUser);
                    boolean changed = !Objects.equals(newValue, originalValue);
                    profileViewModel.setChangedAt(fieldIndex, changed);
                }
            }
        });
    }


    /**
     * Sets the values on the user view model and 'commits' the changes to the db.
     * Also resets the changes flag in the view model to hide the apply button.
     * */
    private void applyChanges() {

        User user = userViewModel.userLiveData.getValue();
        if (user!=null) {
            user.setFirstName(binding.letFirstName.getText());
            user.setLastName(binding.letLastName.getText());
            user.setEmail(binding.letEmail.getText());
            userViewModel.updateUser(user);
            profileViewModel.resetChanges();

        }
    }

}