package com.seg2505.uTaste.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;


import com.seg2505.uTaste.R;
import com.seg2505.uTaste.databinding.ActivityAuthenticationBinding;
import com.seg2505.uTaste.data.AppDatabase;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.utils.Security;

import java.util.concurrent.Executors;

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

//        UserViewModel userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
//        userViewModel.setUserIdToObserve(1);// TODO

//        authBinding.setUserVMod(userViewModel);
//        authBinding.setTest("Hello World");
//        authBinding.setLifecycleOwner(this);

//        userViewModel.userLiveData.observe(this, user -> {
//            if (user != null) {
//                user.setFirstName("HAHAHAHAH"); // TODO
//                userViewModel.updateUser(user);
//            }
//        });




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


    }

    public void onAuthLogin(View view) {

        Executors.newSingleThreadExecutor().execute(() -> {

            AppDatabase db = AppDatabase.getDatabase(this);


            User user = db.userDao().findByEmail(authBinding.textAuthUsername.getText().toString());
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

    private void authFail() {
        Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show();
        Log.i("AuthenticationActivity", "Login failed");
        authBinding.textAuthUsername.requestFocus();
        authBinding.textAuthUsername.setText("");
        authBinding.textAuthPwd.setText("");

    }

    private void startActivityWithUserUid(Class<? extends AppCompatActivity> activityClass, int userUid) {
        Intent intent = new Intent(this, activityClass);
        intent.putExtra(EXTRA_USER_UID, userUid);
        startActivity(intent);
//        finish(); // TODO we might not want this
    }

    private void login(User user){
        authBinding.textAuthUsername.setText("");
        authBinding.textAuthPwd.setText("");

        View v =  getCurrentFocus();
        if (v != null) {
            v.clearFocus();
        }

        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
        Log.i("AuthenticationActivity", "Login successful");

        switch (user.getRole()){
            case ADMIN:
                startActivityWithUserUid(AdminActivity.class, user.getUid());
                break;
            case CHEF:
                startActivityWithUserUid(ChefActivity.class, user.getUid());
                break;
            case WAITER:
                startActivityWithUserUid(WaiterActivity.class, user.getUid());
                break;
        }

    }


    public void onAuthHelp(View view) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.AppTheme_Dialog_Rounded);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_auth_help_layout, null);
        builder.setView(dialogView);

        AlertDialog helpDialog = builder.create();

        Button gotItButton = dialogView.findViewById(R.id.btn_dialog_got_it);
        gotItButton.setOnClickListener(v -> {
            helpDialog.dismiss();
        });

        helpDialog.show();
    }


}