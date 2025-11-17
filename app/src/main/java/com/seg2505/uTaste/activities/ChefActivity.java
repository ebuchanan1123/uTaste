package com.seg2505.uTaste.activities;

import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.EditText;
import android.widget.ProgressBar;
import androidx.appcompat.app.AlertDialog;
import com.seg2505.uTaste.data.Ingredient;
import com.seg2505.uTaste.databinding.ActivityChefBinding;
import com.seg2505.uTaste.utils.DebugUtils;

import java.util.List;

import retrofit2.Call;

/**
 * Subclass of LoggedInActivity to provide the appropriate Chef layout.
 * (Currently mainly for organizational purposes)
 */
public class ChefActivity extends LoggedInActivity<ActivityChefBinding> {
    @Override
    protected ActivityChefBinding inflateBinding(LayoutInflater inflater) {
        return ActivityChefBinding.inflate(inflater); // provide the correct layout
    }

    @Override
    protected void onDebug() {
        new AlertDialog.Builder(this)
                .setTitle("Debug Actions")
                .setItems(new CharSequence[]{"Generate Ingredients", "Action 2", "Action 3"}, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            final EditText input = new EditText(this);
                            input.setInputType(InputType.TYPE_CLASS_NUMBER);

                            new AlertDialog.Builder(this)
                                    .setTitle("How many ingredients?")
                                    .setView(input)
                                    .setPositiveButton("OK", (dialogInterface, i) -> {
                                        String countStr = input.getText().toString();
                                        if (countStr.isEmpty()) {
                                            android.widget.Toast.makeText(this, "Please enter a number", android.widget.Toast.LENGTH_SHORT).show();
                                            return;
                                        }
                                        int count = Integer.parseInt(countStr);

                                        AlertDialog.Builder progressDialogBuilder = new AlertDialog.Builder(this);
                                        progressDialogBuilder.setTitle("Fetching ingredients...");
                                        ProgressBar progressBar = new ProgressBar(this);
                                        progressDialogBuilder.setView(progressBar);
                                        progressDialogBuilder.setCancelable(true);

                                        AlertDialog progressDialog = progressDialogBuilder.create();

                                        final Call<?>[] call = new Call[1];

                                        progressDialog.setOnCancelListener(dialog1 -> {
                                            if (call[0] != null) {
                                                call[0].cancel();
                                            }
                                        });

                                        progressDialog.show();

                                        call[0] = DebugUtils.fetchIngredients(this, count, new DebugUtils.BarcodeCallback() {
                                            @Override
                                            public void onSuccess(List<Ingredient> ingredients) {
                                                if (progressDialog.isShowing()) {
                                                    progressDialog.dismiss();
                                                    Log.d("ChefActivity", "Ingredients: " + ingredients);
                                                    android.widget.Toast.makeText(ChefActivity.this, "Got and inserted " + ingredients.size() + " ingredients", android.widget.Toast.LENGTH_SHORT).show();
                                                }
                                            }

                                            @Override
                                            public void onFailure(Throwable t) {
                                                if (progressDialog.isShowing()) {
                                                    progressDialog.dismiss();
                                                    if (call[0].isCanceled()) {
                                                        android.widget.Toast.makeText(ChefActivity.this, "Fetch cancelled", android.widget.Toast.LENGTH_SHORT).show();
                                                    } else {
                                                        Log.e("ChefActivity", "Failed to get ingredients", t);
                                                        android.widget.Toast.makeText(ChefActivity.this, "Failed to get ingredients", android.widget.Toast.LENGTH_SHORT).show();
                                                    }
                                                }
                                            }
                                        });
                                    })
                                    .setNegativeButton("Cancel", null)
                                    .show();
                            break;
                        case 1:
                            android.widget.Toast.makeText(this, "Action 2 selected", android.widget.Toast.LENGTH_SHORT).show();
                            break;
                        case 2:
                            android.widget.Toast.makeText(this, "Action 3 selected", android.widget.Toast.LENGTH_SHORT).show();
                            break;
                    }
                })
                .show();
    }
}
