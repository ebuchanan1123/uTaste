package com.seg2505.uTaste;

import static org.junit.Assert.*;
import org.junit.Test;

// Import the User class you just created
import com.seg2505.uTaste.models.User;

public class UserTest {

    // Test Case 1: Test successful creation of a Chef user with valid data
    @Test
    public void user_createChef_isCorrect() {
        User user = new User("ChefJohn", "password123", User.Role.CHEF);
        assertNotNull(user);
        assertEquals("ChefJohn", user.getUsername());
        assertEquals(User.Role.CHEF, user.getRole());
    }

    // Test Case 2: Test successful creation of an Admin user
    @Test
    public void user_createAdmin_isCorrect() {
        User user = new User("AdminUser", "securePass9", User.Role.ADMIN);
        assertEquals("AdminUser", user.getUsername());
        assertEquals(User.Role.ADMIN, user.getRole());
    }

    // Test Case 3: Test successful creation of a Waiter user
    @Test
    public void user_createWaiter_isCorrect() {
        User user = new User("WaiterBob", "waiterpass5", User.Role.WAITER);
        assertEquals("WaiterBob", user.getUsername());
        assertEquals(User.Role.WAITER, user.getRole());
    }

    // Test Case 4: Test that constructor throws exception for a null username
    @Test(expected = IllegalArgumentException.class)
    public void user_constructor_throwsExceptionForNullUsername() {
        new User(null, "password123", User.Role.WAITER);
    }

    // Test Case 5: Test that constructor throws exception for a short username
    @Test(expected = IllegalArgumentException.class)
    public void user_constructor_throwsExceptionForShortUsername() {
        new User("ab", "password123", User.Role.WAITER);
    }

    // Test Case 6: Test that constructor throws exception for a username with special characters
    @Test(expected = IllegalArgumentException.class)
    public void user_constructor_throwsExceptionForInvalidUsernameChars() {
        new User("user-name!", "password123", User.Role.WAITER);
    }

    // Test Case 7: Test that constructor throws exception for a null password
    @Test(expected = IllegalArgumentException.class)
    public void user_constructor_throwsExceptionForNullPassword() {
        new User("GoodUser", null, User.Role.CHEF);
    }

    // Test Case 8: Test that constructor throws exception for a short password
    @Test(expected = IllegalArgumentException.class)
    public void user_constructor_throwsExceptionForShortPassword() {
        new User("GoodUser", "pass1", User.Role.CHEF);
    }

    // Test Case 9: Test that constructor throws exception for a password without a number
    @Test(expected = IllegalArgumentException.class)
    public void user_constructor_throwsExceptionForPasswordWithoutNumber() {
        new User("GoodUser", "longpassword", User.Role.CHEF);
    }

    // Test Case 10: Test that constructor throws exception for a null role
    @Test(expected = IllegalArgumentException.class)
    public void user_constructor_throwsExceptionForNullRole() {
        new User("ValidUser", "validPassword1", null);
    }

    // Test Case 11: Test that checkPassword returns true for correct password
    @Test
    public void checkPassword_returnsTrueForCorrectPassword() {
        User user = new User("TestUser", "password123", User.Role.WAITER);
        assertTrue(user.checkPassword("password123"));
    }

    // Test Case 12: Test that checkPassword returns false for incorrect password
    @Test
    public void checkPassword_returnsFalseForIncorrectPassword() {
        User user = new User("TestUser", "password123", User.Role.WAITER);
        assertFalse(user.checkPassword("wrongpassword"));
    }

    // Test Case 13: Test changing username to a valid new username
    @Test
    public void setUsername_updatesWithValidUsername() {
        User user = new User("OldName", "password123", User.Role.CHEF);
        user.setUsername("NewName");
        assertEquals("NewName", user.getUsername());
    }

    // Test Case 14: Test that setPassword throws exception for an invalid new password
    @Test(expected = IllegalArgumentException.class)
    public void setPassword_throwsExceptionForInvalidPassword() {
        User user = new User("TestUser", "password123", User.Role.WAITER);
        user.setPassword("short");
    }
}
