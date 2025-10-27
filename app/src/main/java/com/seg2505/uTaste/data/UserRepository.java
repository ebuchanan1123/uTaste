package com.seg2505.uTaste.data;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.utils.Security;
import com.seg2505.uTaste.utils.UserHelpers;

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
    private final Handler mainHandler;

    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        userDao = db.userDao();
        databaseWriteExecutor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public LiveData<User> getUserById(int uid) {
        return userDao.loadLiveDataById(uid);
    }

    public List<String> getAllEmailsSync() {
        return userDao.getAllEmailsSync();
    }

    /**
     * Adds a new user to othe db.
     * @param user The user to add.
     * */
    public void insert(User user) {
        databaseWriteExecutor.execute(() -> {
            userDao.insert(user);
            Log.d("UserRepository", "User inserted: " + user.getEmail());
        });
    }

    /**
     * Updates a user in the db.
     * @param user The user to update.
     * */
    public void update(User user) {
        databaseWriteExecutor.execute(() -> {
            user.setLastModified(new Date());
            userDao.update(user);
            Log.d("UserRepository", "User updated in DB: " + user.getEmail());
        });
    }


    /**
     * Returns a LiveData list of users by role.
     * @param role The role to filter by.
     * @return LiveData list of users
    * */
    public LiveData<List<User>> loadUsersByRole(Role role) {
        return userDao.loadLiveDataByRole(role.name());
    }

    /**
     * Deletes a user from the db.
     * @param u The user to delete.
     * */
    public void deleteUser(User u) {
        databaseWriteExecutor.execute(() -> userDao.delete(u));
    }

    public User getAdmin() {
        return userDao.getByRole(Role.ADMIN).get(0);
    }

    public interface VoidCallback { void onComplete(boolean success); }
    public interface UserCallback { void onResult(@Nullable User user); }

    public void resetPasswordToDefault(@NonNull User u, @Nullable VoidCallback cb) {
        databaseWriteExecutor.execute(() -> {
            boolean ok;
            try {
                u.resetPwd();
                userDao.update(u);
                ok = true;
            } catch (Exception e) {
                ok = false;
            }

            if (cb != null) {
                final boolean result = ok;
                mainHandler.post(() -> cb.onComplete(result));
            }
        });
    }


    public void getOneByRole(@NonNull Role role, @NonNull UserCallback cb) {
        databaseWriteExecutor.execute(() -> {
            User user = null;
            try {
                user = userDao.loadOneByRole(role);
            } catch (Exception e) {
                Log.e("UserRepository", "getOneByRole failed", e);
            }
            final User finalUser = user;
            mainHandler.post(() -> cb.onResult(finalUser));
        });
    }
}
