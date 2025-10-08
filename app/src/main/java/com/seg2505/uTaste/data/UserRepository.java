package com.seg2505.uTaste.data;
import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.seg2505.uTaste.Role;

import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/*
* User Repository is a layer between the database and the ViewModel.
* It provides a clean API for data access to the rest of the application.
* TODO there will also be a RECIPE repository.
* */
public class UserRepository {
    private UserDao userDao;
    private ExecutorService databaseWriteExecutor;

    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        userDao = db.userDao();
        databaseWriteExecutor = Executors.newSingleThreadExecutor();
    }

    public LiveData<User> getUserById(int uid) {
        return userDao.loadLiveDataById(uid); // LiveData for observation
    }

    public LiveData<List<User>> getAllUsers() {
        return userDao.getAll();
    }

    public LiveData<List<User>> getAllUsersByRole(Role role) { // TODO this will be used to display all the waiters to the admin
        return userDao.getAllByRole(role);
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
     * Deletes a user from the db.
     * @param uid The user to delete.
     * */
    public void deleteUserById(int uid) {
        // TODO we will use this to delete the waiters
        databaseWriteExecutor.execute(() -> {
            userDao.deleteUserById(uid);
            Log.d("UserRepository", "User deleted with UID: " + uid);
        });
    }


//    public LiveData<List<User>> getAllUsers() {
//        return userDao.getAll();
//    }
}
