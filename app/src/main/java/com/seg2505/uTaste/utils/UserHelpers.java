package com.seg2505.uTaste.utils;

import android.util.Log;

import androidx.annotation.DrawableRes;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.data.User;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/**
 * Helper methods related to User objects.
 * These helper methods could well be inside of User but keeps classes smaller and more focused.
*/
public class UserHelpers {
    public static final String DEFAULT_ADMIN_PASSWORD  = "admin_pwd";
    public static final String DEFAULT_CHEF_PASSWORD   = "chef_pwd";
    public static final String DEFAULT_WAITER_PASSWORD = "waiter_pwd";
    public static final String DEFAULT_PASSWORD = "default";
    private static final int ENTRY_MAX_LENGTH = 20;

    private static final @DrawableRes int[] WAITER_PFP_IMAGES = {
            R.drawable.profile_circle,
            R.drawable.waiter_girl,
            R.drawable.waiter_guy,
            R.drawable.waiter_girl2,
            R.drawable.waiter_guy2,
            R.drawable.waiter_girl3,
            R.drawable.waiter_guy3,
            R.drawable.waiter_guy4,

    };
    private static final @DrawableRes int[] ADMIN_PFP_IMAGES = {
            R.drawable.profile_circle,
            R.drawable.king,
            R.drawable.koopatroopa,
            R.drawable.tux,
            R.drawable.duck,

    };
    private static final @DrawableRes int[] CHEF_PFP_IMAGES = {
            R.drawable.profile_circle,
            R.drawable.chef,
            R.drawable.chef4,
            R.drawable.chef2,
            R.drawable.chef3,

    };


    /**
     * Returns a random profile image resource ID for the given role.
     * This is used when creating new users to assign them a random profile picture based on their role.
     * @param role The role of the user.
     * @return A drawable resource ID representing a profile image.
     */
    public static @DrawableRes int getRandomPfp(Role role){

        @DrawableRes int[] pfp_imgs = getProfileImgsOfRole(role);

        return pfp_imgs[(int)(Math.random() * (pfp_imgs.length))];

    }
    /**
     * Returns the array of profile image resource IDs for the given role.
     * @param role The role of the user.
     * @return An array of drawable resource IDs representing profile images for the specified role.
     * @throws IllegalArgumentException if the role is unknown.
     */
    public static @DrawableRes int[] getProfileImgsOfRole(Role role){
        switch (role){
            case WAITER:
                return WAITER_PFP_IMAGES;
            case ADMIN:
                return ADMIN_PFP_IMAGES;
            case CHEF:
                return CHEF_PFP_IMAGES;
            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
    }

    /**
     * Cycles to the next profile image resource ID for the given role based on the current pfp.
     * @param currentPfpResId The current profile picture resource ID.
     * @param role The role of the user.
     * @return The next profile picture resource ID.
     */
    public static @DrawableRes int getNextPfp(int currentPfpResId , Role role){
        @DrawableRes int[] pfp_imgs = getProfileImgsOfRole(role);

        if (currentPfpResId == -1) {
            return pfp_imgs[0];
        }

        int index = -1;
        for (int i = 0; i < pfp_imgs.length; i++) {
            if (pfp_imgs[i] == currentPfpResId) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            // if wrong role or something else went wrong
            Log.e("getNextPfp()","getNextPfp: currentPfpResId not found in pfp_imgs");
            return pfp_imgs[0];
        }

        if (index == pfp_imgs.length - 1) {
            return pfp_imgs[0];
        } else {
            return pfp_imgs[index + 1];
        }


    }

    /**
     * Cycles to the next profile image resource ID for the given user based on their current pfp.
     * @param user The user whose profile picture is to be cycled.
     * @return The next profile picture resource ID.
     */
    public static @DrawableRes int getNextPfp(User user){

        @DrawableRes int currentPfpResId = user.getPfpResId();
        Role role = user.getRole();
        return getNextPfp(currentPfpResId, role);

    }

    // https://stackoverflow.com/questions/8204680/java-regex-email
    /**
     * Validate email format.
     * @param email candidate email
     * @return null if valid, otherwise an error message
     */
    public static String getIfErrorEmail(String email) {
        if (email == null || email.trim().isEmpty()) return "Must not be empty.";
        boolean ok = email.matches("(?i)^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$");
        return ok ? null : "Please enter a valid email address";
    }

    /**
     * Validate a normal textual entry (first/last name): must be non-empty and contain no digits.
     * @param e candidate string
     * @return null if valid, otherwise an error message
     */
    public static String getIfErrorNormalEntry(String e){
        if (e == null || e.trim().isEmpty()) {
            return "Must not be empty.";
        }

        // too long
        if (e.length() > ENTRY_MAX_LENGTH) {
            return "Must be less than "+ENTRY_MAX_LENGTH+" characters.";
        }


        if (e.matches(".*\\d.*")) { // returns true if there are no digits
            return "Must not contain numbers.";
        }
        return null;
    }

    public static String getIfErrorLastName(String lastName) {
       return getIfErrorNormalEntry(lastName);
    }

    public static String getIfErrorFirstName(String firstName) {
        return getIfErrorNormalEntry(firstName);
    }

    public static String getDefaultPassword(Role role) {
        switch (role) {
            case ADMIN:  return DEFAULT_ADMIN_PASSWORD;
            case CHEF:   return DEFAULT_CHEF_PASSWORD;
            case WAITER: return DEFAULT_WAITER_PASSWORD;
            default:     return DEFAULT_PASSWORD;
        }
    }

    public static int getDefaultPfp(Role role) {
        return getNextPfp(-1, role);

    }
}
