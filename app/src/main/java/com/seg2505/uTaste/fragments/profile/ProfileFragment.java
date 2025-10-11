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
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.custom.LabeledEditText;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserRepository;
import com.seg2505.uTaste.data.UserViewModel;
import com.seg2505.uTaste.databinding.FragmentProfileBinding;
import com.seg2505.uTaste.utils.UserHelpers;
import com.seg2505.uTaste.utils.UserLaunchNavigationHelper;


import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.function.Function;
// import java.util.HashMap;

/**
 * A fragment representing the Profile screen.
 * Allows the user to view and edit their profile information.
 * Changes are temporarily stored in the ProfileViewModel until applied.
 * Back button and logout handling with confirmation if there are unsaved changes.
 * */
public class ProfileFragment extends Fragment {
    private ProfileViewModel profileViewModel;
    private UserViewModel userViewModel;
    private FragmentProfileBinding binding;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    profileViewModel = new ViewModelProvider(this,
        ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().getApplication()))
        .get(ProfileViewModel.class);
        userViewModel = new ViewModelProvider(requireActivity()).get(UserViewModel.class);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);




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

        // setup back pressed behavior
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                attemptExit(() -> {

                    setEnabled(false);
                    back();
                    setEnabled(true);
                });
            }
        });

        // loading the emails for validation of uniqueness TODO : is this a good pattern
        UserRepository ur = new UserRepository(requireActivity().getApplication());
                Executors.newSingleThreadExecutor().execute(()->{
                    profileViewModel.allEmails.postValue(ur.getAllEmailsSync());
                });

        // Initialize profile fields from the currently observed user when available.
        userViewModel.userLiveData.observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                // Use profile picture from view model if it exists, otherwise use user's picture
                int displayPfp = profileViewModel.profilePicture.getValue() != null && profileViewModel.profilePicture.getValue() != 0
                    ? profileViewModel.profilePicture.getValue()
                    : user.getPfpResId();
                binding.profileImage.setImageResource(displayPfp);

                // only set them if empty which is only when the fragment is created for the first time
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

        // Bind error LiveData to LabeledEditText instances
        bindErrorLiveData(profileViewModel.firstNameError, binding.letFirstName);
        bindErrorLiveData(profileViewModel.lastNameError, binding.letLastName);
        bindErrorLiveData(profileViewModel.emailError, binding.letEmail);

        profileViewModel.hasAnyErrors.observe(getViewLifecycleOwner(), hasErrors -> {
            if (hasErrors) {
                binding.btnApplyLayoutBtn.setAlpha(0.5f);
            } else {
                binding.btnApplyLayoutBtn.setAlpha(1.0f);
            }
        });


        setupMenu();
    }

    void back(){
        NavHostFragment.findNavController(this).popBackStack();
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

    /**
     * Shows a dialog prompting the user to save/discard changes before proceeding.
     * @param proceedAction action to run if the user confirms or chooses to save.
     */
    private void showConfirmDialog(Runnable proceedAction) {

        if (profileViewModel.hasErrors()){
            new AlertDialog.Builder(requireContext())
                    .setTitle("Discard changes?")
                    .setMessage("You have unsaved changes. You can't save your changes as some fields have errors. Do you want to cancel or discard?")
                    .setNegativeButton("Discard", (d, w) -> {
                        profileViewModel.resetChanges();
                        proceedAction.run();
                    })
                    .setNeutralButton("Cancel", null)
                    .show();
            return;
        }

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
            NavController navController = Navigation.findNavController(requireView());
            navController.navigate(R.id.changePasswordFragment);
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
                // TODO: i dont like the index pattern.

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
                // clear any validation error for this field as user types
                switch (fieldIndex) {
                    case FIRST_NAME_INDEX:
                        validateFirstName(newValue);
                        break;
                    case LAST_NAME_INDEX:
                        validateLastName(newValue);
                        break;
                    case EMAIL_INDEX:
                        validateEmailFormat(newValue);
                        break;
                }
            }
        });
    }

    // validations
    private void validateFirstName(String v) {
    String err = UserHelpers.getIfErrorFirstName(v);
        profileViewModel.setFirstNameError(err);
    }
    private void validateLastName(String v) {
    String err = UserHelpers.getIfErrorLastName(v);
        profileViewModel.setLastNameError(err);
    }
    private void validateEmailFormat(String email) {

        String formatErr = UserHelpers.getIfErrorEmail(email);
        if (formatErr != null) {
            profileViewModel.setEmailError(formatErr);
            return;
        }

        if (profileViewModel.getAllEmails().contains(email)) {
            profileViewModel.setEmailError("Email already in use.");
            return;
        }

        profileViewModel.setEmailError(null);
    }

    // Helper to bind an error LiveData<String> to a LabeledEditText instance
    private void bindErrorLiveData(MutableLiveData<String> errorLiveData, LabeledEditText labeledEditText) {
        errorLiveData.observe(getViewLifecycleOwner(), err -> {
            if (labeledEditText != null) {
                Log.d("myBUG", "error: " + err);
                labeledEditText.setErrorMsg(err);
            }
        });
    }

    /**
     * Sets the values on the user view model and 'commits' the changes to the db.
     * Also resets the changes flag in the view model to hide the apply button.
     * */
    private void applyChanges() {

        if (profileViewModel.hasErrors()) {
            Toast.makeText(getContext(), "Fix Errors!", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = userViewModel.userLiveData.getValue();
        if (user != null) {

            String firstName = profileViewModel.firstName.getValue();
            String lastName = profileViewModel.lastName.getValue();
            String email = profileViewModel.email.getValue();

            if (firstName != null) user.setFirstName(firstName);
            if (lastName != null) user.setLastName(lastName);
            if (email != null) user.setEmail(email);

            Integer pfp = profileViewModel.profilePicture.getValue();
            if (pfp != null && pfp != 0) user.setPfpResId(pfp);

            userViewModel.updateUser(user);
            profileViewModel.resetChanges();
        }
    }

    /*
    * Setting the menu of the toolbar for the profile fragment
    * This sets up the behavior of the up button
    *
    * */
    private void setupMenu() {
        MenuHost menuHost = requireActivity();

        menuHost.addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull android.view.Menu menu, @NonNull android.view.MenuInflater menuInflater) {}

            @Override
            public boolean onMenuItemSelected(@NonNull android.view.MenuItem menuItem) {
                if (menuItem.getItemId() == android.R.id.home) {
                    attemptExit(() -> back());
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner());
    }


}