package com.seg2505.uTaste.activities;

import android.content.Intent;
import android.database.sqlite.SQLiteConstraintException;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.db.AppDatabase;
import com.seg2505.uTaste.db.User;
import com.seg2505.uTaste.db.UserDao;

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

            User admin = new User("Jeff","Bongos","admin@admin", Role.ADMIN);
            User chef = new User("Gromit","Verd","chef@chef", Role.CHEF);

            try {
                userDao.insertAll(admin, chef);
            } catch (SQLiteConstraintException e) {
                Log.i("uDataBase", "Admin and Chef already exists.");

            }



            User admin2 = userDao.findByEmail("admin@admin");
            User chef2 = userDao.findByEmail("chef@chef");

            Log.d("TEST", admin2.toString());
            Log.d("TEST", chef2.toString());
        });



        startActivity(new Intent(this, AuthenticationActivity.class));
        finish(); // so the user can't go back to the launcher



    }

}