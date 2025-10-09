package com.seg2505.uTaste.fragments.profile;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.seg2505.uTaste.data.UserRepository;

import java.net.HttpCookie;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.HashSet;
import java.util.Set;

public class ProfileViewModel extends AndroidViewModel {
    public final MutableLiveData<String> firstName = new MutableLiveData<>("");
    public final MutableLiveData<String> lastName = new MutableLiveData<>("");
    public final MutableLiveData<String> email = new MutableLiveData<>("");
    public final MutableLiveData<Integer> profilePicture = new MutableLiveData<>(0);
    // error messages (null or empty means no error)
    public final MutableLiveData<String> firstNameError = new MutableLiveData<>(null);
    public final MutableLiveData<String> lastNameError = new MutableLiveData<>(null);
    public final MutableLiveData<String> emailError = new MutableLiveData<>(null);

    // LiveData to indicate if any field currently has a validation error
    private final MutableLiveData<Boolean> _hasAnyErrors = new MutableLiveData<>(false);
    public final LiveData<Boolean> hasAnyErrors = _hasAnyErrors;

    private final UserRepository userRepository;
    private final MutableLiveData<List<String>> allEmails = new MutableLiveData<>();

    // Array to track individual field changes
    private final boolean[] fieldHasChanged = new boolean[4];
    public static final int FIRST_NAME_INDEX = 0;
    public static final int LAST_NAME_INDEX = 1;
    public static final int EMAIL_INDEX = 2;
    public static final int PROFILE_PICTURE_INDEX = 3;

    // LiveData to observe if any field has changed
    private final MutableLiveData<Boolean> _hasAnyChanges = new MutableLiveData<>(false);
    public final LiveData<Boolean> hasAnyChanges = _hasAnyChanges;

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository(application);
        LiveData<List<String>> repoEmails = userRepository.getAllEmails();
        allEmails.setValue(repoEmails.getValue());


    }

    public void setChangedAt(int index, boolean changed) {
        if (index >= 0 && index < fieldHasChanged.length) {
            if (fieldHasChanged[index] != changed) { // Only update if the state actually changes
                fieldHasChanged[index] = changed;
                updateHasAnyChanges();
            }
        }
    }

    private boolean calculateHasAnyChanges() {
        for (boolean changed : fieldHasChanged) {
            if (changed) {
                return true;
            }
        }
        return false;
    }

    public void updateHasAnyChanges() {
        _hasAnyChanges.setValue(calculateHasAnyChanges());
    }

    public void resetChanges() {
        Arrays.fill(fieldHasChanged, false);
        updateHasAnyChanges(); // Update the LiveData after resetting

        resetErrors(); // Clear any validation errors when changes are reset
    }

    public void setFirstNameError(String msg) { firstNameError.setValue(msg); updateHasAnyErrors(); }
    public void setLastNameError(String msg) { lastNameError.setValue(msg); updateHasAnyErrors(); }
    public void setEmailError(String msg) { emailError.setValue(msg); updateHasAnyErrors(); }


    private void updateHasAnyErrors() {
        boolean any = (firstNameError.getValue() != null && !firstNameError.getValue().isEmpty())
                || (lastNameError.getValue() != null && !lastNameError.getValue().isEmpty())
                || (emailError.getValue() != null && !emailError.getValue().isEmpty());
        _hasAnyErrors.setValue(any);
    }

    public void resetErrors() {
        firstNameError.setValue(null);
        lastNameError.setValue(null);
        emailError.setValue(null);
        updateHasAnyErrors();
    }


    /**
     * Convenience method to check synchronously if there are any validation errors.
     */
    public boolean hasErrors() {
        Boolean v = _hasAnyErrors.getValue();
        return v != null && v;
    }

    public List<String> getAllEmails() {
        Log.d("myBUG", "getAllEmails: " + allEmails.getValue());
        if (allEmails.getValue() == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(allEmails.getValue()) {
        };

    }
}
