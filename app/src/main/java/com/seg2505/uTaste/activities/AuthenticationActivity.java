package com.seg2505.uTaste.activities;

import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.databinding.DataBindingUtil;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.UserRepository;
import com.seg2505.uTaste.databinding.ActivityAuthenticationBinding;
import com.seg2505.uTaste.data.AppDatabase;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.utils.KeyboardDismisser;
import com.seg2505.uTaste.utils.Security;

import java.util.List;
import java.util.concurrent.Executors;

import com.seg2505.uTaste.utils.UserLaunchNavigationHelper;

/**
 * Login Screen.
 * Verifies password and routes the user to the proper logged in activity based on their role.
 * */

public class AuthenticationActivity extends BaseActivity {

    public static final String EXTRA_USER_UID = "userUid";

    private ActivityAuthenticationBinding authBinding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        authBinding = DataBindingUtil.setContentView(this, R.layout.activity_authentication);

        // Click login button with enter key is pressed in password field
        authBinding.textAuthPwd.setOnEditorActionListener(
                (v, actionId, event) -> {
                    if (actionId == EditorInfo.IME_ACTION_DONE) {

                        authBinding.btnAuthLogin.performClick();
                        return true;
                    }
                    return false;
                }
        );

        new KeyboardDismisser(this, List.of(authBinding.container));

    }

    @Override
    protected void onDebug() {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(this);
            List<User> users = db.userDao().getAllUsers();

            runOnUiThread(() -> {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("DEBUG: Choose a user to login");

                String[] userItems = new String[users.size()];
                for (int i = 0; i < users.size(); i++) {
                    userItems[i] = users.get(i).getRole() +" : "+ users.get(i).getFullName();
                }

                builder.setItems(userItems, (dialog, which) -> {
                    login(users.get(which));
                });

                builder.show();
            });
        });
    }

    /**
     * Handles login button click.
     * @param view The login button view.
     */
    public void onAuthLogin(View view) {

        Executors.newSingleThreadExecutor().execute(() -> {

            AppDatabase db = AppDatabase.getDatabase(this);


            User user = db.userDao().findByEmail(authBinding.textAuthUsername.getText().toString().toLowerCase());
            if (user == null) {

                runOnUiThread(this::authFail);
                return;
            }

            String passwordInput = authBinding.textAuthPwd.getText().toString();
            String salt = user.getSalt();
            String passwordHash = user.getPasswordHash();

            if (Security.verifyPassword(passwordInput, passwordHash, salt)) {
                runOnUiThread(() -> this.login(user));
            } else {
                runOnUiThread(this::authFail);
            }

        });

    }

    /**
     * Handles failed authentication attempt.
     */
    private void authFail() {
        Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show();
        Log.i("AuthenticationActivity", "Login failed");
        authBinding.textAuthUsername.requestFocus();
        authBinding.textAuthUsername.setText("");
        authBinding.textAuthPwd.setText("");

    }


    /**
     * Handles successful login.
     * @param user The user to login.
     */
    private void login(User user){
        authBinding.textAuthUsername.setText("");
        authBinding.textAuthPwd.setText("");

        View v =  getCurrentFocus();
        if (v != null) {
            v.clearFocus();
        }

        Log.i("AuthenticationActivity", "Login successful");

        UserLaunchNavigationHelper.saveLoggedInUserId(this, user.getUid());
        UserLaunchNavigationHelper.navigateToRoleBasedActivity(this, user);
        finish();
    }


    /**
     * Handles help button click to show authentication help dialog.
     * @param view The help button view.
     */
    public void onAuthHelp(View view) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.AppTheme_Dialog_Rounded);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_auth_help_layout, null);
        builder.setView(dialogView);

        AlertDialog helpDialog = builder.create();

        // setting up the launching of the mail app with the admin email
        TextView tvEmail = dialogView.findViewById(R.id.tvEmail); // IMPORTANT: use dialogView, not findViewById(this)
        tvEmail.setPaintFlags(tvEmail.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        UserRepository userRepository = new UserRepository(getApplication());

        Executors.newSingleThreadExecutor().execute(() -> {



            User admin = userRepository.getAdmin();
            String adminEmail = admin.getEmail();

            if (adminEmail == null || adminEmail.isEmpty()) {
                runOnUiThread(() -> tvEmail.setText("No admin email found."));
                return;
            }

            runOnUiThread(() -> {
                tvEmail.setText(adminEmail);

                tvEmail.setOnClickListener(v -> {
                    String subject = "Requesting Support for uTaste Authentication";
                    String body = "Hello "+admin.getFullName()+",\n\nI need help logging in... \n[DESCRIBE YOUR PROBLEM HERE]";

                    // Build mailto URI with subject and body
                    String uriText = "mailto:" + adminEmail
                            + "?subject=" + Uri.encode(subject)
                            + "&body=" + Uri.encode(body);

                    Intent intent = new Intent(Intent.ACTION_SENDTO);
                    intent.setData(Uri.parse(uriText));

                    if (intent.resolveActivity(getPackageManager()) != null) {
                        startActivity(intent);
                    }
                });
            });
        });




        Button gotItButton = dialogView.findViewById(R.id.btn_dialog_got_it);
        gotItButton.setOnClickListener(v -> helpDialog.dismiss());

        helpDialog.show();
    }


}