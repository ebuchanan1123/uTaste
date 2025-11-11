package com.seg2505.uTaste.myopenfoodfacts;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface OpenFoodFactsApi {
    @GET("api/v0/product/{barcode}.json")
    Call<JsonObject> getProduct(@Path("barcode") String barcode);
}

