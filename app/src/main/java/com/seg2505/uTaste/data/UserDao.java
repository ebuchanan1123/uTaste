package com.seg2505.uTaste.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;


import com.seg2505.uTaste.Role;

import java.util.List;

/*
* Data Access object for the user table.
* This is used to access the Room database.
* The sql query code is in the @Query decorator
* */
@Dao
public interface UserDao {
//    @Query("SELECT * FROM user")
//    List<User> getAll();

    @Query("SELECT * FROM User")
    LiveData<List<User>> getAll();

    @Query("SELECT * FROM user WHERE role = :role")
    LiveData<List<User>> getAllByRole(Role role); // TODO this will be used to display all the waiters to the admin

    @Query("SELECT * FROM user WHERE uid LIKE :userId LIMIT 1")
    User loadById(int userId);

    @Query("SELECT * FROM user WHERE email LIKE :email LIMIT 1")
    User findByEmail(String email);

    @Query("SELECT COUNT(*) FROM user WHERE role = :role")
    int countUsersWithRoleBlocking(Role role);
    @Insert
    void insertAll(User... users);

    @Query("SELECT * FROM user WHERE uid = :uid LIMIT 1")
    LiveData<User> loadLiveDataById(int uid);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(User user);

    @Update
    void update(User user);

    @Query("DELETE FROM user WHERE uid = :uid")
    void deleteUserById(int uid);

    //Used to sort waiters by last name in alphabetical order in waiter list
    @Query("SELECT * FROM `user` WHERE role = :role ORDER BY last_name COLLATE NOCASE, first_name COLLATE NOCASE")
    LiveData<List<User>> loadLiveDataByRole(String role);


    @Delete
    int delete(User u);

    @Query("SELECT COUNT(*) FROM `user` WHERE email = :email")
    int countByEmail(String email);



    @Query("SELECT email FROM user")
    LiveData<List<String>> getAllEmails();

    @Query("SELECT email FROM user")
    List<String> getAllEmailsSync();




}


