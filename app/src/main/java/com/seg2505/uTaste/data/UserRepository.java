package com.seg2505.uTaste.data;

import android.app.Application;
import android.os.Handler;                 // 👈 changed (moved to top, used below)
import android.os.Looper;                  // 👈
import android.util.Log;

import androidx.annotation.NonNull;       // 👈
import androidx.annotation.Nullable;      // 👈
import androidx.lifecycle.LiveData;

import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.utils.Security;  // 👈
import com.seg2505.uTaste.utils.UserHelpers; // 👈

import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/*
 * User Repository is a layer between the database and the ViewModel.
 * It provides a clean API for data access to the rest of the application.
 */
public class UserRepository {
    private final UserDao userDao;
    private final ExecutorService databaseWriteExecutor;
    private final Handler mainHandler;     // 👈 changed (new: to post results to main)

    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        userDao = db.userDao();
        databaseWriteExecutor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper()); // 👈 changed
    }

    /** Returns a LiveData User from the database by id. */
    public LiveData<User> getUserById(int uid) {
        return userDao.loadLiveDataById(uid);
    }

    /** Returns a LiveData list of all users. */
    public LiveData<List<User>> getAllUsers() {
        return userDao.getAll();
    }

    /** Return all emails as a List of Strings. */
    public List<String> getAllEmailsSync() {
        return userDao.getAllEmailsSync();
    }

    /** Adds a new user to the DB. */
    public void insert(User user) {
        databaseWriteExecutor.execute(() -> {
            userDao.insert(user);
            Log.d("UserRepository", "User inserted: " + user.getEmail());
        });
    }

    /** Updates a user in the DB. */
    public void update(User user) {
        databaseWriteExecutor.execute(() -> {
            user.setLastModified(new Date());
            userDao.update(user);
            Log.d("UserRepository", "User updated in DB: " + user.getEmail());
        });
    }

    /** Returns a LiveData list of users by role. */
    public LiveData<List<User>> loadUsersByRole(Role role) {
        // Your DAO takes String for role (based on earlier code)
        return userDao.loadLiveDataByRole(role.name());
    }

    /** Deletes a user from the DB. */
    public void deleteUser(User u) {
        databaseWriteExecutor.execute(() -> userDao.delete(u));
    }

    public User getAdmin() {
        return userDao.getByRole(Role.ADMIN).get(0);
    }

    // ---------- Callbacks ----------
    public interface VoidCallback { void onComplete(boolean success); }
    public interface UserCallback { void onResult(@Nullable User user); }

    /**
     * Reset a specific user's password to the default for their role.
     * No need for User setters; we update via DAO with a targeted UPDATE.
     */
    public void resetPasswordToDefault(@NonNull User u, @Nullable VoidCallback cb) { // 👈 changed
        databaseWriteExecutor.execute(() -> {                                        // 👈 changed (use databaseWriteExecutor)
            boolean ok;
            try {
                String defaultPwd = UserHelpers.getDefaultPassword(u.getRole());
                String salt = Security.generateSalt();
                String hash = Security.hashPassword(defaultPwd, salt);

                long now = System.currentTimeMillis();
                userDao.updatePasswordAndSalt(u.getUid(), hash, salt, now);          // 👈 changed (DAO UPDATE)
                ok = true;
            } catch (Exception e) {
                Log.e("UserRepository", "resetPasswordToDefault failed", e);
                ok = false;
            }

            if (cb != null) {
                final boolean result = ok;
                mainHandler.post(() -> cb.onComplete(result));                       // 👈 changed
            }
        });
    }

    /**
     * Fetch one user by role (Admin/Chef helpers for the fragment).
     */
    public void getOneByRole(@NonNull Role role, @NonNull UserCallback cb) {         // 👈 changed
        databaseWriteExecutor.execute(() -> {                                        // 👈 changed
            User user = null;
            try {
                user = userDao.loadOneByRole(role); // your DAO uses Role parameter
            } catch (Exception e) {
                Log.e("UserRepository", "getOneByRole failed", e);
            }
            final User finalUser = user;
            mainHandler.post(() -> cb.onResult(finalUser));                           // 👈 changed
        });
    }
}
