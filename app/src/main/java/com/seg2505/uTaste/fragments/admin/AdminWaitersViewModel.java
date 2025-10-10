
package com.seg2505.uTaste.fragments.admin;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserRepository;
import com.seg2505.uTaste.utils.Role;
import com.seg2505.uTaste.utils.Security;

import java.util.Date;
import java.util.List;

public class AdminWaitersViewModel extends AndroidViewModel {

    private final UserRepository repo;
    private final LiveData<List<User>> waitersLiveData;

    public AdminWaitersViewModel(@NonNull Application application) {
        super(application);
        // If your repository exposes getInstance, you can switch to:
        // repo = UserRepository.getInstance(application);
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
        String salt = Security.generateSalt();
        String hash = Security.hashPassword(rawPassword, salt);

        User u = new User();
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setEmail(email);
        u.setSalt(salt);
        u.setPasswordHash(hash);
        u.setRole(Role.WAITER);
        u.setCreatedAt(new Date());
        u.setLastModified(new Date());
        repo.insertUser(u); // or repo.insertUser(u, cb) if you added a callback
    }

    public void updateWaiter(User original, String firstName, String lastName, String email, String maybeNewPassword) {
        User u = new User();
        u.setUid(original.getUid());
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setEmail(email);
        u.setRole(Role.WAITER);
        u.setCreatedAt(original.getCreatedAt());
        u.setLastModified(new Date());

        if (maybeNewPassword != null && !maybeNewPassword.trim().isEmpty()) {
            String salt = Security.generateSalt();
            String hash = Security.hashPassword(maybeNewPassword, salt);
            u.setSalt(salt);
            u.setPasswordHash(hash);
        } else {
            u.setSalt(original.getSalt());
            u.setPasswordHash(original.getPasswordHash());
        }

        repo.updateUser(u);
    }
}
