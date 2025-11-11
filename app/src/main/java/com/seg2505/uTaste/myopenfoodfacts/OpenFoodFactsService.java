package com.seg2505.uTaste.myopenfoodfacts;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class OpenFoodFactsService {
    private static final String BASE_URL = "https://world.openfoodfacts.org/";
    private static Retrofit retrofit;
    private static OpenFoodFactsApi api;

    public static OpenFoodFactsApi getInstance() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        if (api == null) {
            api = retrofit.create(OpenFoodFactsApi.class);
        }
        return api;
    }

}
