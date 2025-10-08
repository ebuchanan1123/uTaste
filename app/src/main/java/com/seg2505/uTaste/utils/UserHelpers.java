package com.seg2505.uTaste.utils;

import android.util.Log;

import androidx.annotation.DrawableRes;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.data.User;

/**
 * Helper methods related to User objects.
*/
public class UserHelpers {

    private static final @DrawableRes int[] WAITER_PFP_IMAGES = {
            R.drawable.waiter_girl,
            R.drawable.waiter_guy,
            R.drawable.waiter_girl2,
            R.drawable.waiter_guy2,
            R.drawable.waiter_girl3,
            R.drawable.waiter_guy3,
            R.drawable.waiter_guy4,

    };
    private static final @DrawableRes int[] ADMIN_PFP_IMAGES = {
            R.drawable.king,
            R.drawable.koopatroopa,
            R.drawable.tux,
            R.drawable.duck,

    };
    private static final @DrawableRes int[] CHEF_PFP_IMAGES = {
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

    /**
     * When the users are first created, this is the default password.
     * @param role The role of the user.
     * */
    public static String getDefaultPassword(Role role) {
        return "1";
        // TODO : re enable this:

//        switch (role) {
//            case ADMIN:
//                return "admin_pwd";
//            case CHEF:
//                return "chef_pwd";
//            case WAITER:
//                return "waiter_pwd";
//            default:
//                throw new IllegalArgumentException("Unknown role: " + role);
//        }
    }

    public static int getDefaultPfp(Role role) {
        return getRandomPfp(role);
    }
}
