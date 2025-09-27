package com.seg2505.uTaste.utils;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatActivity;

import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.activities.AdminActivity;
import com.seg2505.uTaste.activities.AuthenticationActivity;
import com.seg2505.uTaste.activities.ChefActivity;
import com.seg2505.uTaste.activities.LauncherActivity;
import com.seg2505.uTaste.activities.WaiterActivity;
import com.seg2505.uTaste.data.User;

/**
 * Helper class that centralizes user launch navigation logic based on their role.
 * This allows for reusable navigation code that can be shared between different activities.
 */
public class UserLaunchNavigationHelper {

    public static void saveLoggedInUserId(Context context, int userId) {
        SharedPreferences prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        prefs.edit().putInt("user_id", userId).apply();
    }
    
    public static int getLoggedInUserId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        return prefs.getInt("user_id", -1); 
    }

    public static void logout(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        prefs.edit().remove("user_id").apply();

        Intent intent = new Intent(context, LauncherActivity.class); // TODO launcher activity? needed to be this for when we delete the data base so its regenerated
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }
    
    /**
     * Navigate to the appropriate activity based on user role
     * @param context Current context
     * @param user User object containing role information
     */
    public static void navigateToRoleBasedActivity(Context context, User user) {
        navigateToRoleBasedActivity(context, user.getRole(), user.getUid());
    }
    
    /**
     * Navigate to the appropriate activity based on user role and ID
     * @param context Current context
     * @param role User's role
     * @param userUid User's unique ID
     */
    public static void navigateToRoleBasedActivity(Context context, Role role, int userUid) {
        Class<? extends AppCompatActivity> activityClass = getActivityClassForRole(role);
        
        if (activityClass != null) {
            Intent intent = new Intent(context, activityClass);
            intent.putExtra(AuthenticationActivity.EXTRA_USER_UID, userUid);
            context.startActivity(intent);
        } else {
            throw new IllegalArgumentException("Unknown role: " + role);
        }
    }
    
    /**
     * Get the activity class for a specific role
     * @param role User role
     * @return Activity class for the role, or null if role is unknown
     */
    public static Class<? extends AppCompatActivity> getActivityClassForRole(Role role) {
        if (role == null) {
            return null;
        }
        
        switch (role) {
            case ADMIN:
                return AdminActivity.class;
            case CHEF:
                return ChefActivity.class;
            case WAITER:
                return WaiterActivity.class;
            default:
                return null;
        }
    }
 

}