package com.seg2505.uTaste.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.Role;
import com.seg2505.uTaste.utils.Security;
import com.seg2505.uTaste.utils.UserHelpers;

import java.util.Date;

/*
* User as it will appear in the database
* Uses Room the manage the db
* This class possess user attributes and functionality.
* TODO this will later be used as the base class for all users like Admin, Chef and Waiter.
* */
@Entity(tableName = "user",
        indices = {@Index(value = {"email"}, unique = true)})
public class User {

    @PrimaryKey(autoGenerate = true)
    private int uid;

    @ColumnInfo(name = "first_name")
    private String firstName;

    @ColumnInfo(name = "last_name")
    private String lastName;

    @ColumnInfo(name = "email")
    private String email;

    @ColumnInfo(name = "password_hash")
    private String passwordHash;

    @ColumnInfo(name = "salt")
    private String salt;

    @ColumnInfo(name = "role")
    private Role role;

    @ColumnInfo(name = "created_at")
    private Date createdAt;
    @ColumnInfo(name = "last_modified")
    private Date lastModified;

    @ColumnInfo(name = "pfp_res_id")
    private int pfpResId;


    @Ignore
    public User(String email, Role role) {
        this.email = email;
        this.role = role;
        this.createdAt = new Date();
        this.lastModified = new Date();
        this.salt = Security.generateSalt();
        this.passwordHash = Security.hashPassword(getDefaultPassword(role), salt);
        this.pfpResId = getDefaultPfp(role);

    }



    @Ignore
    public User(String firstName, String lastName, String email, Role role){
        this(email, role);
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public User(
            int uid,
            String firstName,
            String lastName,
            String email,
            Role role,
            Date createdAt,
            Date lastModified,
            String passwordHash,
            String salt,
            int pfpResId
    ){
        this.uid = uid;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
        this.createdAt = createdAt;
        this.lastModified = lastModified;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.pfpResId = pfpResId;

    } // for Room.


    // setters and getters
    public int getUid() {return uid;}
    public void setUid(int uid) {this.uid = uid;}
    public String getFirstName() {return firstName;}
    public void setFirstName(String firstName) {this.firstName = firstName;}
    public String getLastName() {return lastName;}
    public void setLastName(String lastName) {this.lastName = lastName;}
    public String getFullName() { return firstName + " " + lastName; }
    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}
    public Role getRole() {return role;}
    public void setRole(Role role) {this.role = role;}
    public Date getCreatedAt(){return createdAt;}
    public void setCreatedAt(Date createdAt){this.createdAt = createdAt;}
    public Date getLastModified(){return lastModified;}
    public void setLastModified(Date lastModified){this.lastModified = lastModified;}

    public String getPasswordHash(){return passwordHash;}
    public String getSalt(){return salt;}

    public int getPfpResId(){return pfpResId;}
    public void setPfpResId(int pfpResId){this.pfpResId = pfpResId;}

    /**
     * Change user password with validation
     * @param lastPassword Current password for verification
     * @param newPassword New password to set
     * @param newPasswordConfirmation Confirmation of new password
     * @throws IllegalArgumentException if validation fails
     */
    public void changePassword(String lastPassword, String newPassword, String newPasswordConfirmation) {

        if (!newPassword.equals(newPasswordConfirmation)) { // Validate passwords match
            throw new IllegalArgumentException("New passwords do not match");
        }

        if (newPassword.length() < 6) { // Validate minimum length
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        if (!Security.verifyPassword(lastPassword, this.passwordHash, this.salt)) { // Verify current password
            throw new IllegalArgumentException("Current password is incorrect");
        }

        if (lastPassword.equals(newPassword)) { // Check if new password is different
            throw new IllegalArgumentException("New password must be different from current password");
        }

        // Generate new salt and hash
        this.salt = Security.generateSalt();
        this.passwordHash = Security.hashPassword(newPassword, this.salt);
    }

    @NonNull
    public String toString() {
        return "User{" +
                "uid=" + uid + '\n'+
                "- firstName='" + firstName + '\n' +
                "- lastName='" + lastName + '\n' +
                "- email='" + email + '\n' +
                "- role=" + role + '\n' +
                "- createdAt=" + createdAt + '\n' +
                "- lastModified=" + lastModified + '\n' +
                "- pfpResId=" + pfpResId +
                '}';
    }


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

    private static int getDefaultPfp(Role role) {
        return UserHelpers.getRandomPfp(role);
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }


}
