package com.seg2505.uTaste.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.seg2505.uTaste.Role;

import java.util.List;

@Dao
public interface UserDao {
    @Query("SELECT * FROM user")
    List<User> getAll();

    @Query("SELECT * FROM user WHERE uid LIKE :userId LIMIT 1")
    User loadById(int userId);

    @Query("SELECT * FROM user WHERE email LIKE :email LIMIT 1")
    User findByEmail(String email);

    @Query("SELECT COUNT(*) FROM user WHERE role = :role")
    int countUsersWithRoleBlocking(Role role);
    @Insert
    void insertAll(User... users);


    @Query("SELECT * FROM user WHERE uid = :uid LIMIT 1")
    LiveData<User> loadLiveDataById(int uid); // For observable load

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(User user);

    @Update // Add the Update annotation
    void update(User user); // Method to update a user

    @Query("DELETE FROM user WHERE uid = :uid")
    void deleteUserById(int uid);
}


