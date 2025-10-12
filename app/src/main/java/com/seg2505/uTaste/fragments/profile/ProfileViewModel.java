package com.seg2505.uTaste.fragments.profile;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.seg2505.uTaste.data.UserRepository;

import java.net.HttpCookie;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.HashSet;
import java.util.Set;
/**
 * ViewModel for managing profile data and tracking changes.
 * It holds the user's profile information and tracks if any field has been modified.
 */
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
    public final MutableLiveData<List<String>> allEmails = new MutableLiveData<>();

    // Array to track individual field changes
    private final boolean[] fieldHasChanged = new boolean[4];
    public static final int FIRST_NAME_INDEX = 0;
    public static final int LAST_NAME_INDEX = 1;
    public static final int EMAIL_INDEX = 2;
    public static final int PROFILE_PICTURE_INDEX = 3;

    // LiveData to observe if any field has changed
    private final MutableLiveData<Boolean> _hasAnyChanges = new MutableLiveData<>(false);
    public final LiveData<Boolean> hasAnyChanges = _hasAnyChanges;

    /**
     * Constructor for ProfileViewModel.
     * @param application Application context
     */
    public ProfileViewModel(@NonNull Application application) {
        super(application);

    }

    /**
     * Sets the change status for a specific field and updates the overall change status.
     * @param index Index of the field (0: firstName, 1: lastName, 2: email, 3: profilePicture) TODO: i dont like this pattern
     * @param changed True if the field has changed, false otherwise
     */
    public void setChangedAt(int index, boolean changed) {
        if (index >= 0 && index < fieldHasChanged.length) {
            if (fieldHasChanged[index] != changed) { // Only update if the state actually changes
                fieldHasChanged[index] = changed;
                updateHasAnyChanges();
            }
        }
    }

    /**
     * Calculates if any field has changed.
     * @return True if any field has changed, false otherwise
     */
    private boolean calculateHasAnyChanges() {
        for (boolean changed : fieldHasChanged) {
            if (changed) {
                return true;
            }
        }
        return false;
    }

    /**
     * Updates the LiveData indicating if any field has changed.
     */
    public void updateHasAnyChanges() {
        _hasAnyChanges.setValue(calculateHasAnyChanges());
    }

    /**
     * Resets all change tracking flags to false and updates the overall change status.
     * Also clears any validation errors.
     */
    public void resetChanges() {
        Arrays.fill(fieldHasChanged, false);
        updateHasAnyChanges(); // Update the LiveData after resetting

        resetErrors(); // Clear any validation errors when changes are reset
    }

    public void setFirstNameError(String msg) { firstNameError.setValue(msg); updateHasAnyErrors(); }
    public void setLastNameError(String msg) { lastNameError.setValue(msg); updateHasAnyErrors(); }
    public void setEmailError(String msg) { emailError.setValue(msg); updateHasAnyErrors(); }


    /**
     * Updates the LiveData indicating if any field has a validation error.
     */
    private void updateHasAnyErrors() {
        boolean any = (firstNameError.getValue() != null && !firstNameError.getValue().isEmpty())
                || (lastNameError.getValue() != null && !lastNameError.getValue().isEmpty())
                || (emailError.getValue() != null && !emailError.getValue().isEmpty());
        _hasAnyErrors.setValue(any);
    }

    /**
     * Resets all validation error messages to null and updates the overall error status.
     */
    public void resetErrors() {
        firstNameError.setValue(null);
        lastNameError.setValue(null);
        emailError.setValue(null);
        updateHasAnyErrors();
    }

    /**
     * Checks if any field currently has a validation error.
     * @return True if any field has an error, false otherwise
     */
    public boolean hasErrors() {
        Boolean v = _hasAnyErrors.getValue();
        return v != null && v;
    }

    /**
     * Gets a list of all emails of users in the database.
     * @return List of all emails lowercase
     */
    public List<String> getAllEmails() {
        if (allEmails.getValue() == null) {
            return new ArrayList<>();
        }
        // to lower all
        allEmails.getValue().replaceAll(String::toLowerCase);
        return new ArrayList<>(allEmails.getValue()) {
        };

    }
}
