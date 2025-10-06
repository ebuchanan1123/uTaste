package com.seg2505.uTaste.fragments.profile;


import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import static com.seg2505.uTaste.fragments.profile.ProfileViewModel.EMAIL_INDEX;
import static com.seg2505.uTaste.fragments.profile.ProfileViewModel.FIRST_NAME_INDEX;
import static com.seg2505.uTaste.fragments.profile.ProfileViewModel.LAST_NAME_INDEX;
import static com.seg2505.uTaste.fragments.profile.ProfileViewModel.PROFILE_PICTURE_INDEX;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModelProvider;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.activities.LoggedInActivity;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.databinding.FragmentProfileBinding;
import com.seg2505.uTaste.utils.UserHelpers;
import com.seg2505.uTaste.utils.UserLaunchNavigationHelper;


import java.util.Objects;
import java.util.function.Function;

public class ProfileFragment extends Fragment {
    private ProfileViewModel profileViewModel;
    private UserViewModel userViewModel;
    private FragmentProfileBinding binding;
    private OnBackPressedCallback profileBackCallback;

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


        binding.btnRevert.setOnClickListener(v-> revertChanges());

        binding.btnEditPassword.setOnClickListener(v-> editPwd());

        binding.btnLogout.setOnClickListener(v-> logout());

        binding.profileImageContainerBtn.setOnClickListener(v -> {
            User user = userViewModel.userLiveData.getValue();
            if (user != null) {

                int currentPfp = profileViewModel.profilePicture.getValue() != null && profileViewModel.profilePicture.getValue() != 0
                        ? profileViewModel.profilePicture.getValue()
                        : user.getPfpResId();

                int next = UserHelpers.getNextPfp(currentPfp, user.getRole());

                profileViewModel.profilePicture.setValue(next);

                boolean changed = (next != user.getPfpResId());
                profileViewModel.setChangedAt(PROFILE_PICTURE_INDEX, changed);

                binding.profileImage.setImageResource(next); // TODO this is here since we dont use @{} for the pfp (which is probably fine)
            }
        });

//        Log.d("myBUG", "adding profile fragment back button handler");
//
//        // Standard Fragment back press handling - registered with ViewLifecycleOwner
//        profileBackCallback = new OnBackPressedCallback(true) {
//            @Override
//            public void handleOnBackPressed() {
//                Toast.makeText(requireContext(), "Back button pressed on PROFILE FRAGMENT", Toast.LENGTH_SHORT).show();
////                Log.d("myBUG", "profile fragment handleOnBackPressed (callback enabled=" + isEnabled() + ")");
////                attemptExit(() -> {
////                    // Use NavController to go back (avoids re-entering dispatcher callbacks)
////                    setEnabled(false);
////                    requireActivity().getOnBackPressedDispatcher().onBackPressed();
////
////                });
//            }
//        };
//
//        Log.d("myBUG","getViewLifecycleOwner: "+getViewLifecycleOwner());
//
//        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), profileBackCallback);
//        Log.d("myBUG", "profile fragment back callback registered (isEnabled=" + profileBackCallback.isEnabled() + ")");



        userViewModel.userLiveData.observe(getViewLifecycleOwner(), user -> {
            if (user != null) {

                // Use profile picture from view model if it exists, otherwise use user's picture
                int displayPfp = profileViewModel.profilePicture.getValue() != null && profileViewModel.profilePicture.getValue() != 0
                    ? profileViewModel.profilePicture.getValue()
                    : user.getPfpResId();
                binding.profileImage.setImageResource(displayPfp);

                // init the profile fields from the user
                // only set them if empty which is only when  the fragment is created for the first time
                if (Objects.equals(profileViewModel.firstName.getValue(), "")) {
                    profileViewModel.firstName.setValue(user.getFirstName());
                }
                if (Objects.equals(profileViewModel.lastName.getValue(), "")) {
                    profileViewModel.lastName.setValue(user.getLastName());
                }
                if (Objects.equals(profileViewModel.email.getValue(), "")) {
                    profileViewModel.email.setValue(user.getEmail());
                }
                if (profileViewModel.profilePicture.getValue() == null || profileViewModel.profilePicture.getValue() == 0) {
                    profileViewModel.profilePicture.setValue(user.getPfpResId());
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
        binding.btnApplyLayoutBtn.setOnClickListener(v-> applyChanges());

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

    void logout(){
        attemptExit(() -> UserLaunchNavigationHelper.logout(requireContext()));
    }

    private void attemptExit(Runnable proceedAction) {
        if (Boolean.TRUE.equals(profileViewModel.hasAnyChanges.getValue())) {
            showConfirmDialog(proceedAction);
        } else {
            proceedAction.run();
        }
    }


    private void showConfirmDialog(Runnable proceedAction) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Discard changes?")
                .setMessage("You have unsaved changes. Do you want to save or discard?")
                .setPositiveButton("Save", (d, w) -> {
                    applyChanges();
                    proceedAction.run();
                })
                .setNegativeButton("Discard", (d, w) -> {
                    profileViewModel.resetChanges();
                    proceedAction.run();
                })
                .setNeutralButton("Cancel", null)
                .show();
    }

    private void revertChanges() {

        User user = userViewModel.userLiveData.getValue();

        if (user != null) {
            profileViewModel.firstName.setValue(user.getFirstName());
            profileViewModel.lastName.setValue(user.getLastName());
            profileViewModel.email.setValue(user.getEmail());
            profileViewModel.profilePicture.setValue(user.getPfpResId());
            profileViewModel.resetChanges();

            // Update the UI to show the original profile picture
            binding.profileImage.setImageResource(user.getPfpResId()); // TODO this is here since we dont use @{} for the pfp
        }

    }

    private void editPwd() {
        Toast.makeText(getContext(), "Not Implemented!", Toast.LENGTH_SHORT).show();
         // implement user.changePassword()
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

            if (profileViewModel.profilePicture.getValue() != null && profileViewModel.profilePicture.getValue() != 0) {
                user.setPfpResId(profileViewModel.profilePicture.getValue());
            }
            
            userViewModel.updateUser(user);
            profileViewModel.resetChanges();

        }
    }

}