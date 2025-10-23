package com.seg2505.uTaste.fragments.admin;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserRepository;


import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for Admin to manage Waiters.
 * Persists data related to Waiters.
 */
public class AdminWaitersViewModel extends AndroidViewModel {

    private final UserRepository repo;
    private final LiveData<List<User>> waitersLiveData;
    public final MutableLiveData<List<String>> allEmails = new MutableLiveData<>();

    /**
     * Constructor for AdminWaitersViewModel.
     * Initializes the UserRepository and loads Waiters.
     * @param app Application context
     */
    public AdminWaitersViewModel(@NonNull Application app) {
        super(app);
        repo = new UserRepository(app);
        waitersLiveData = repo.loadUsersByRole(Role.WAITER);
    }
    
    /**
     * Gets a LiveData list of all Waiters.
     * @return LiveData list of Waiters
     */
    public LiveData<List<User>> getWaiters() {
        return waitersLiveData;
    }

    /**
     * Deletes a waiter from the database.
     * */
    public void deleteWaiter(@NonNull User waiter) {
        repo.deleteUser(waiter);
    }

    /**
     * Adds a new waiter to the database.
     * */
    public void insert(@NonNull User waiter) {
        repo.insert(waiter);
    }

    /**
     * Updates a user in the database
     * */
    public void update(User updatedUser) {
        if (updatedUser != null && updatedUser.getUid() != 0) {
            repo.update(updatedUser);

            Log.i("WaiterViewModel", "Update request sent for user: " + updatedUser.getEmail());
        } else {
            Log.w("WaiterViewModel", "Attempted to update a null user or user with no ID.");
        }
    }

    /**
     * Gets a list of all emails of users in the database.
     * @return List of all emails lowercase
     * */
    public List<String> getAllEmails() {
        if (allEmails.getValue() == null) {
            return new ArrayList<>();
        }
        // to lower all
        allEmails.getValue().replaceAll(String::toLowerCase);
        return new ArrayList<>(allEmails.getValue()) {
        };

    }

    public void resetWaiterPassword(@NonNull User waiter) {
        // Use the repository helper that resets a specific user's password to the default
        repo.resetPasswordToDefault(waiter, /*cb*/ null);
    }


}
