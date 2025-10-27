package com.seg2505.uTaste.activities;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.UserRepository;
import com.seg2505.uTaste.databinding.ActivityAdminBinding;
import com.seg2505.uTaste.data.User;
import com.seg2505.uTaste.Role;

import com.seg2505.uTaste.utils.UserHelpers;

/**
 * Subclass of LoggedInActivity to provide the appropriate Admin layout.
 * (Currently mainly for organizational purposes)
 * Uses the NavHost in activity_admin.xml. No manual fragment transactions.
 */
public class AdminActivity extends LoggedInActivity<ActivityAdminBinding> {

    @NonNull
    @Override
    protected ActivityAdminBinding inflateBinding(@NonNull LayoutInflater inflater) {
        return ActivityAdminBinding.inflate(inflater);
    }


    @Override
    protected void onDebug() {

        View dialogView = LayoutInflater.from(this).inflate(
                com.seg2505.uTaste.R.layout.dialog_generate_waiters, null);

        EditText etCount = dialogView.findViewById(R.id.et_waiter_count);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Generate Waiters")
                .setView(dialogView)
                .setPositiveButton("Go", null) // do it later since we want to keep it open
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String txt = etCount.getText() == null ? "" : etCount.getText().toString().trim();

            int count;
            try {
                count = Integer.parseInt(txt);
                if (count <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                etCount.setError("Please enter a positive number");
                return;
            }

            generateAndInsertWaiters(count);
            dialog.dismiss();
        });


    }

    private void generateAndInsertWaiters(int count) {
        UserRepository repo = new UserRepository(getApplication());

        // hard coded since it's only for testing
        String[] funnyFirst = new String[]{
            "Mario","Luigi","Peach","Toad","Yoshi","Bowser","Wario","Waluigi","Daisy","Rosalina",
            "Donkey","Diddy","Toadette","Birdo","Kamek","BowserJr","DryBones","ShyGuy","Koopa","Goomba"
        };

        String[] funnyLast = new String[]{
            "Mushroom","Kart","Kingdom","Coin","Shell","Star","Galaxy","Kong","Castle","Track",
            "Island","Fort","Springs","Ruins","Field","Valley","Cave","Town","Village","Cruiser"
        };

        for (int i = 0; i < count; i++) {
            String first = funnyFirst[(int) (Math.random() * funnyFirst.length)];
            String last = funnyLast[(int) (Math.random() * funnyLast.length)];

            String f4 = first.trim();
            String l4 = last.trim();
            f4 = f4.length() <= 4 ? f4 : f4.substring(0,4);
            l4 = l4.length() <= 4 ? l4 : l4.substring(0,4);
            String localPart = (f4 + "." + l4 + (int) (Math.random() * 1000)).toLowerCase();
            String email = localPart + "@example.com";

            User u = new User(first, last, email, Role.WAITER);
            u.setPfpResId(UserHelpers.getRandomPfp(Role.WAITER));
            repo.insert(u);
        }

        Toast.makeText(this, "Requested generation of " + count + " waiters", Toast.LENGTH_SHORT).show();
    }
}

