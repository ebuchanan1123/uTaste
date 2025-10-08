package com.seg2505.uTaste.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.data.AppDatabase;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserDao;
import com.seg2505.uTaste.utils.UserLaunchNavigationHelper;

import java.util.concurrent.Executors;

/**
 * The Launcher Activity is the entry point of the app.
 * - headless
 * - checks if a user is already logged in
 * - makes sure the default admin and chef accounts exist
 * */
public class LauncherActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Executors.newSingleThreadExecutor().execute(()->{
            AppDatabase db = AppDatabase.getDatabase(this);
            UserDao userDao = db.userDao();

            // Setup default users if they don't exist yet

            if (userDao.countUsersWithRoleBlocking(Role.ADMIN) == 0) {
                User admin = new User("Jeff","Bongos","a", Role.ADMIN); // TODO use actual emails this is just for testing
                userDao.insertAll(admin);

            }else{
                Log.i("uDataBase", "Admin already exists.");
            }

            if (userDao.countUsersWithRoleBlocking(Role.CHEF) == 0) {
                User chef = new User("Koopa","Troopa","c", Role.CHEF); // TODO use actual emails this is just for testing
                userDao.insertAll(chef);

            }else{
                Log.i("uDataBase", "Chef already exists.");
            }

            // TODO WAITER FOR TESTING ONLY (SINCE ADMIN CREATES THE WAITERS):
            if (userDao.countUsersWithRoleBlocking(Role.WAITER) == 0) {
                User waiter = new User("Tux","Penguin","w", Role.WAITER);
                userDao.insertAll(waiter);

            }else{
                Log.i("uDataBase", "Waiter already exists.");
            }
            
            // Check if a user is already logged in TODO: do we actually want this?
            if(UserLaunchNavigationHelper.getLoggedInUserId(this) != -1){
                User u = userDao.loadById(UserLaunchNavigationHelper.getLoggedInUserId(this));
                if(u != null){
                    Log.i("LauncherActivity", "Logged in user found in SharedPreferences: ["+u.getEmail()+" : "+u.getRole()+"] Launching role-based activity.");
                    UserLaunchNavigationHelper.navigateToRoleBasedActivity(this, u);
                    overridePendingTransition(0, 0); // it looked weird with the animation so we disable it
                    finish();
                }else{
                    Log.i("LauncherActivity", "User not found in database. Launching authentication activity.");
                    launchAuthenticationActivity();
                }

            }else{
                    Log.i("LauncherActivity", "No user is logged in. Launching authentication activity.");
                    launchAuthenticationActivity();
                }
        });

    }

    /**
     * Launches the AuthenticationActivity and finishes this one.
     * */
    private void launchAuthenticationActivity() {
        startActivity(new Intent(this, AuthenticationActivity.class));
        finish(); // so the user can't go back to the launcher

    }

}