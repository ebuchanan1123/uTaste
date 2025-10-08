package com.seg2505.uTaste.fragments.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Arrays;
/**
 * ViewModel for managing profile data and tracking changes.
 * It holds the user's profile information and tracks if any field has been modified.
 */
public class ProfileViewModel extends ViewModel {
    public final MutableLiveData<String> firstName = new MutableLiveData<>("");
    public final MutableLiveData<String> lastName = new MutableLiveData<>("");
    public final MutableLiveData<String> email = new MutableLiveData<>("");
    public final MutableLiveData<Integer> profilePicture = new MutableLiveData<>(0);

    // Array to track individual field changes
    private final boolean[] fieldHasChanged = new boolean[4];
    public static final int FIRST_NAME_INDEX = 0;
    public static final int LAST_NAME_INDEX = 1;
    public static final int EMAIL_INDEX = 2;
    public static final int PROFILE_PICTURE_INDEX = 3;

    // LiveData to observe if any field has changed
    private final MutableLiveData<Boolean> _hasAnyChanges = new MutableLiveData<>(false);
    public final LiveData<Boolean> hasAnyChanges = _hasAnyChanges;


    public void setChangedAt(int index, boolean changed) {
        if (index >= 0 && index < fieldHasChanged.length) {
            if (fieldHasChanged[index] != changed) { // Only update if the state actually changes
                fieldHasChanged[index] = changed;
                updateHasAnyChanges();
            }
        }
    }

    // Renamed from hasAnyChanges() to avoid conflict with the LiveData property
    private boolean calculateHasAnyChanges() {
        for (boolean changed : fieldHasChanged) {
            if (changed) {
                return true;
            }
        }
        return false;
    }

    private void updateHasAnyChanges() {
        _hasAnyChanges.setValue(calculateHasAnyChanges());
    }

    public void resetChanges() {
        Arrays.fill(fieldHasChanged, false);
        updateHasAnyChanges(); // Update the LiveData after resetting
    }
}
