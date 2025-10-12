package com.seg2505.uTaste.data;
import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.seg2505.uTaste.Role;

import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import androidx.annotation.Nullable;
import android.os.Handler;
import android.os.Looper;


/*
* User Repository is a layer between the database and the ViewModel.
* It provides a clean API for data access to the rest of the application.
* */
public class UserRepository {
    private final UserDao userDao;
    private final ExecutorService databaseWriteExecutor;

    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        userDao = db.userDao();
        databaseWriteExecutor = Executors.newSingleThreadExecutor();


    }
    /**
     * Returns a LiveData User from the database by id.
     * @param uid user id
     * @return LiveData of User or null if not found
     */
    public LiveData<User> getUserById(int uid) {
        return userDao.loadLiveDataById(uid); // LiveData for observation
    }

    /**
     * Returns a LiveData list of all users.
     * @return LiveData list of users
     */
    public LiveData<List<User>> getAllUsers() {
        return userDao.getAll();
    }

    /**
     * Return all emails as a List of Strings.
     */
    public List<String> getAllEmailsSync() {
        return userDao.getAllEmailsSync();
    }

    /**
     * Adds a new user to othe db.
     * @param user The user to add.
     * */
    public void insert(User user) {
        // TODO we will use this to add the waiters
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
}
