package com.seg2505.uTaste.utils;

import android.app.AlertDialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.seg2505.uTaste.R;
import com.seg2505.uTaste.data.Ingredient;
import com.seg2505.uTaste.data.IngredientViewModel;
import com.seg2505.uTaste.myopenfoodfacts.OpenFoodFactsApi;
import com.seg2505.uTaste.myopenfoodfacts.OpenFoodFactsService;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

import retrofit2.Response;

public class IngredientAdditionHelper {

    private final Context context;
    private final IngredientViewModel ingredientViewModel;
    private final LayoutInflater layoutInflater;

    public interface OnIngredientAddedListener {
        void onIngredientAdded(Ingredient ingredient);
    }

    public IngredientAdditionHelper(Context context, IngredientViewModel ingredientViewModel, LayoutInflater layoutInflater) {
        this.context = context;
        this.ingredientViewModel = ingredientViewModel;
        this.layoutInflater = layoutInflater;
    }

    public void showAddIngredientWithBarcodeDialog(String barcode, OnIngredientAddedListener listener) {
        View dialogView = layoutInflater.inflate(R.layout.dialog_add_ingredient, null);

        LinearLayout loadingLayout = dialogView.findViewById(R.id.loading_layout);
        LinearLayout contentLayout = dialogView.findViewById(R.id.content_layout);
        EditText etName = dialogView.findViewById(R.id.et_ingredient_name);
        EditText etQrCode = dialogView.findViewById(R.id.et_barcode);

        etQrCode.setText(barcode);
        etQrCode.setEnabled(false);

        AtomicReference<Ingredient> ingredient = new AtomicReference<>();

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Add Scanned Ingredient")
                .setView(dialogView)
                .setPositiveButton("Add", null)
                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                .create();

        dialog.setCanceledOnTouchOutside(true);
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            ingredient.set(fetchIngredient(barcode));

            if (context instanceof android.app.Activity) {
                ((android.app.Activity) context).runOnUiThread(() -> {
                    loadingLayout.setVisibility(View.GONE);
                    contentLayout.setVisibility(View.VISIBLE);
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);

                    if (ingredient.get() != null && ingredient.get().existsOpenFoodFacts()) {
                        etName.setText(ingredient.get().getName());
                    } else {
                        Toast.makeText(context, "Product not found.", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {

            if(ingredient.get() == null){
                ingredient.set(new Ingredient(barcode, ""));

            }

            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }

            ingredient.get().setName(etName.getText().toString());

            // Insert the ingredient and get its ID
            executor.execute(() -> {
                try {
                    long newId = ingredientViewModel.insertIngredient(ingredient.get()).get();
                    ingredient.get().setId((int) newId);

                    if (context instanceof android.app.Activity) {
                        ((android.app.Activity) context).runOnUiThread(() -> {
                            if (listener != null) {
                                listener.onIngredientAdded(ingredient.get());
                            }
                            dialog.dismiss();
                        });
                    }
                } catch (Exception e) {
                    Log.e("IngredientAdditionHelper", "Error inserting ingredient", e);
                }
            });
        });
    }

    private Ingredient fetchIngredient(String barcode) {
        Ingredient ingredient = null;
        try {
            OpenFoodFactsApi api = OpenFoodFactsService.getInstance();
            Response<JsonObject> response = api.getProduct(barcode).execute(); // synchronous call

            if (response.isSuccessful() && response.body() != null) {
                JsonObject json = response.body();

                Log.d("JSON",json.toString());

                if (json.has("status") && json.get("status").getAsInt() == 0) {
                    return null;
                }

                if (json.has("product")) {
                    JsonObject product = json.getAsJsonObject("product");
                    ingredient = new Ingredient(barcode, "");

                    if (product.has("nutriments")) {
                        JsonObject nutriments = product.getAsJsonObject("nutriments");
                        if(!nutriments.isEmpty()) {
                            ingredient.setCarbohydrates(getSafeDouble(nutriments, "carbohydrates_100g"));
                            ingredient.setFat(getSafeDouble(nutriments, "fat_100g"));
                            ingredient.setFibers(getSafeDouble(nutriments, "fiber_100g"));
                            ingredient.setProteins(getSafeDouble(nutriments, "proteins_100g"));
                            ingredient.setSugar(getSafeDouble(nutriments, "sugars_100g"));
                            ingredient.setEnergy(getSafeDouble(nutriments, "energy-kcal_100g"));

                            ingredient.setExistsOpenFoodFacts(true);
                        }
                    }

                    if (product.has("product_name")) {
                        String name = product.get("product_name").getAsString();
                        ingredient.setName(name);
                        ingredient.setExistsOpenFoodFacts(true);
                    }
                }
            }
        } catch (Exception e) {
            Log.e("IngredientAdditionHelper", "API call failed", e);
        }
        return ingredient;
    }

    private Double getSafeDouble(JsonObject json, String key) {
        if (json.has(key)) {
            try {
                return json.get(key).getAsDouble();
            } catch (Exception e) {
                Log.w("IngredientAdditionHelper", "Could not parse double for key: " + key);
            }
        }
        return null;
    }
}
