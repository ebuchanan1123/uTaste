package com.seg2505.uTaste.fragments.admin;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserRepository;
import com.seg2505.uTaste.data.UserRepository.BoolCallback; // IMPORTANT: use the repo's callback type
import com.seg2505.uTaste.utils.Security;
import com.seg2505.uTaste.utils.UserHelpers;

import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminWaitersViewModel extends AndroidViewModel {

    private final UserRepository repo;
    private final LiveData<List<User>> waitersLiveData;

    public AdminWaitersViewModel(@NonNull Application app) {
        super(app);
        repo = new UserRepository(app);
        waitersLiveData = repo.loadUsersByRole(Role.WAITER);
    }

    public LiveData<List<User>> getWaiters() {
        return waitersLiveData;
    }

    public void deleteWaiter(@NonNull User waiter) {
        repo.deleteUser(waiter);
    }

    // Create waiter: uses default password (no password from UI)
    public void createWaiter(@NonNull String firstName,
                             @NonNull String lastName,
                             @NonNull String emailRaw) {
        String email = emailRaw.trim().toLowerCase(Locale.US);

        String defaultPwd = UserHelpers.getDefaultPassword(Role.WAITER);
        String salt       = Security.generateSalt();
        String hash       = Security.hashPassword(defaultPwd, salt);

        User u = new User();
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setEmail(email);
        u.setRole(Role.WAITER);
        u.setSalt(salt);
        u.setPasswordHash(hash);
        u.setCreatedAt(new Date());
        u.setLastModified(new Date());

        repo.insertUser(u);
    }

    // Update basic fields (no password editing by admin)
    public void updateWaiter(@NonNull User original,
                             @NonNull String firstName,
                             @NonNull String lastName,
                             @NonNull String emailRaw) {
        String email = emailRaw.trim().toLowerCase(Locale.US);

        User u = new User();
        u.setUid(original.getUid());
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setEmail(email);
        u.setRole(Role.WAITER);
        u.setCreatedAt(original.getCreatedAt());
        u.setLastModified(new Date());
        u.setSalt(original.getSalt());
        u.setPasswordHash(original.getPasswordHash());

        repo.updateUser(u);
    }

    // Reset password to default for an existing waiter
    public void resetWaiterPassword(@NonNull User waiter) {
        String defaultPwd = UserHelpers.getDefaultPassword(Role.WAITER);
        String salt       = Security.generateSalt();
        String hash       = Security.hashPassword(defaultPwd, salt);

        User u = new User();
        u.setUid(waiter.getUid());
        u.setFirstName(waiter.getFirstName());
        u.setLastName(waiter.getLastName());
        u.setEmail(waiter.getEmail());
        u.setRole(waiter.getRole());
        u.setCreatedAt(waiter.getCreatedAt());
        u.setLastModified(new Date());
        u.setSalt(salt);
        u.setPasswordHash(hash);

        repo.updateUser(u);
    }

    // IMPORTANT: single signature using the repository's callback ONLY
    public void emailExists(@NonNull String emailRaw, @Nullable BoolCallback cb) {
        String email = emailRaw.trim().toLowerCase(Locale.US);
        repo.doesEmailExist(email, cb);
    }
}
