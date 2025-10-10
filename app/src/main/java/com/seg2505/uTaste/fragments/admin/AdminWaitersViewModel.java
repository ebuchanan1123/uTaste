
package com.seg2505.uTaste.fragments.admin;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserRepository;
import com.seg2505.uTaste.Role;

import java.util.List;

public class AdminWaitersViewModel extends AndroidViewModel{

    private final UserRepository repo;
    private final LiveData<List<User>> waitersLiveData;

    public AdminWaitersViewModel(@NonNull Application application) {
        super(application);
        repo = new UserRepository(application);
        waitersLiveData = repo.loadUsersByRole(Role.WAITER);
    }

    public LiveData<List<User>> getWaiters() {
        return waitersLiveData;
    }

    public void deleteWaiter(User waiter) {
        repo.deleteUser(waiter);
    }

    public void createWaiter(String firstName, String lastName, String email, String rawPassword) {
        User u = User.createWaiter(firstName, lastName, email, rawPassword);
        repo.insert(u);
    }

    public void updateWaiter(User original, String firstName, String lastName, String email, String maybeNewPassword) {
        User u;
        if (maybeNewPassword != null && !maybeNewPassword.trim().isEmpty()) {
            u = User.copyUpdatedWithNewPassword(original, firstName, lastName, email, maybeNewPassword);
        } else {
            u = User.copyUpdated(original, firstName, lastName, email);
        }
        repo.updateUser(u);
    }


}
