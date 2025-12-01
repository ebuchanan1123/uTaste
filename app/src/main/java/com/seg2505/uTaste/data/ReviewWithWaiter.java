package com.seg2505.uTaste.data;

import androidx.room.Embedded;
import androidx.room.Relation;

/**
 * Class to hold a Review with the associated Waiter's User information
 */
public class ReviewWithWaiter {

    @Embedded
    public Review review;

    @Relation(
            parentColumn = "sold_by",
            entityColumn = "uid"
    )
    public User waiter;

    public String getWaiterName() {
        if (waiter != null) {
            return waiter.getFullName();
        }
        return "Unknown Waiter";
    }

    public String getWaiterEmail() {
        if (waiter != null) {
            return waiter.getEmail();
        }
        return "";
    }
}