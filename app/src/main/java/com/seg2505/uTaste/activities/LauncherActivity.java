package com.seg2505.uTaste.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteConstraintException;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.data.AppDatabase;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.data.UserDao;

import java.util.concurrent.Executors;

/**
 * The Launcher Activity is the entry point of the app.
 * It is headless and checks if a user is already logged in.
 * TODO
 * */
public class LauncherActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // TODO: if we want a splash screen do it here

//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_authentication);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });

        // ******** Init ******** //

        // TODO Database stuff?
        // TODO already logged in ?

        Executors.newSingleThreadExecutor().execute(()->{
            AppDatabase db = Room.databaseBuilder(getApplicationContext(),
                    AppDatabase.class, "uTaste.db").build();


            UserDao userDao = db.userDao();

            if (userDao.countUsersWithRoleBlocking(Role.ADMIN) == 0) {
                User admin = new User("Jeff","Bongos","a", Role.ADMIN); // TODO use actual emails this is just for testing
                userDao.insertAll(admin);

            }else{
                Log.i("uDataBase", "Admin already exists.");
            }

            if (userDao.countUsersWithRoleBlocking(Role.CHEF) == 0) {
                User chef = new User("Gromit","Verd","c", Role.CHEF); // TODO use actual emails this is just for testing
                userDao.insertAll(chef);

            }else{
                Log.i("uDataBase", "Chef already exists.");
            }




        });



        startActivity(new Intent(this, AuthenticationActivity.class));
        finish(); // so the user can't go back to the launcher



    }

}