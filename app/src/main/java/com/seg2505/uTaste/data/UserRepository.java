package com.seg2505.uTaste.data;
import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserRepository {
    private UserDao userDao;
    private ExecutorService databaseWriteExecutor;

    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        userDao = db.userDao();
        databaseWriteExecutor = Executors.newSingleThreadExecutor();
    }

    public LiveData<User> getUserById(int uid) {
        return userDao.loadLiveDataById(uid); // LiveData version for observation
    }

    public User getNonObservableUserById(int uid) { // For synchronous fetches if absolutely needed
        return userDao.loadById(uid);
    }

    public void insert(User user) {
        databaseWriteExecutor.execute(() -> {
            userDao.insert(user);
            Log.d("UserRepository", "User inserted: " + user.getEmail());
        });
    }

    public void update(User user) {
        databaseWriteExecutor.execute(() -> {
            user.setLastModified(new Date());
            userDao.update(user);
            Log.d("UserRepository", "User updated in DB: " + user.getEmail());
        });
    }

    public void deleteUserById(int uid) {
        databaseWriteExecutor.execute(() -> {
            userDao.deleteUserById(uid);
            Log.d("UserRepository", "User deleted with UID: " + uid);
        });
    }


//    public LiveData<List<User>> getAllUsers() {
//        return userDao.getAll();
//    }
}
