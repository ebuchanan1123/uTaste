package com.seg2505.uTaste.utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.seg2505.uTaste.data.AppDatabase;
import com.seg2505.uTaste.data.Ingredient;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

public class DebugUtils {

    private static final String API_BASE_URL = "https://world.openfoodfacts.org/";

    private interface OpenFoodFactsService {
        @GET("api/v2/search?categories_tags_en=groceries&countries_tags_en=canada&page_size=100&fields=code,product_name,nutriments")
        Call<JsonObject> getProducts(@Query("page") int page);
    }

    public static Call<JsonObject> fetchIngredients(Context context, int count, BarcodeCallback callback) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(API_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        OpenFoodFactsService service = retrofit.create(OpenFoodFactsService.class);

        int randomPage = new Random().nextInt(10) + 1;

        Call<JsonObject> call = service.getProducts(randomPage);
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    JsonArray products = response.body().getAsJsonArray("products");
                    List<Ingredient> ingredients = new ArrayList<>();
                    for (int i = 0; i < products.size() && i < count; i++) {
                        JsonObject product = products.get(i).getAsJsonObject();
                        if (product.has("code") && product.has("product_name")) {
                            String barcode = product.get("code").getAsString();
                            String productName = product.get("product_name").getAsString();

                            double carbs = 0, fat = 0, sugars = 0, proteins = 0, energy = 0, fiber = 0;

                            if (product.has("nutriments") && product.get("nutriments").isJsonObject()) {
                                JsonObject nutriments = product.getAsJsonObject("nutriments");

                                JsonElement carbsElement = nutriments.get("carbohydrates_100g");
                                if (carbsElement != null && !carbsElement.isJsonNull()) carbs = carbsElement.getAsDouble();

                                JsonElement fatElement = nutriments.get("fat_100g");
                                if (fatElement != null && !fatElement.isJsonNull()) fat = fatElement.getAsDouble();

                                JsonElement sugarsElement = nutriments.get("sugars_100g");
                                if (sugarsElement != null && !sugarsElement.isJsonNull()) sugars = sugarsElement.getAsDouble();

                                JsonElement proteinsElement = nutriments.get("proteins_100g");
                                if (proteinsElement != null && !proteinsElement.isJsonNull()) proteins = proteinsElement.getAsDouble();

                                JsonElement fiberElement = nutriments.get("fiber_100g");
                                if (fiberElement != null && !fiberElement.isJsonNull()) fiber = fiberElement.getAsDouble();

                                JsonElement energyElement = nutriments.get("energy-kcal_100g");
                                if (energyElement != null && !energyElement.isJsonNull()) energy = energyElement.getAsDouble();
                            }

                            ingredients.add(new Ingredient(barcode, productName, new Date(), new Date(), carbs, fat, fiber, proteins, sugars, energy, true));
                        }
                    }

                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        AppDatabase.getDatabase(context).ingredientDao().insertAll(ingredients.toArray(new Ingredient[0]));
                        new Handler(Looper.getMainLooper()).post(() -> callback.onSuccess(ingredients));
                    });
                } else {
                    callback.onFailure(new Exception("Failed to fetch products"));
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                callback.onFailure(t);
            }
        });

        return call;
    }

    public interface BarcodeCallback {
        void onSuccess(List<Ingredient> ingredients);
        void onFailure(Throwable t);
    }
}
