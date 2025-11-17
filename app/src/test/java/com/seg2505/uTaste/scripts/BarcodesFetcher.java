package com.seg2505.uTaste.scripts;

import com.google.gson.annotations.SerializedName;

import org.junit.Test;

import java.io.IOException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

public class BarcodesFetcher {

    private static final String API_URL = "https://world.openfoodfacts.org/";

    interface OpenFoodFactsService {
        @GET("api/v2/search")
        Call<ProductResponse> searchProducts(
                @Query("categories_tags_en") String categories,
                @Query("countries_tags_en") String countries,
                @Query("page_size") int pageSize,
                @Query("page") int page,
                @Query("fields") String fields
        );
    }

    static class ProductResponse {
        @SerializedName("products")
        public List<Product> products;
    }

    static class Product {
        @SerializedName("code")
        public String code;
        @SerializedName("product_name")
        public String productName;
    }

    @Test
    public void fetchRandomBarcodes() throws IOException {
        String categories = "groceries";
        String countries = "canada";
        int pageSize = 100;
        int pageNumber = 1;
        String fields = "code,product_name";

        OpenFoodFactsService service = new Retrofit.Builder()
                .baseUrl(API_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OpenFoodFactsService.class);

        Response<ProductResponse> response = service.searchProducts(categories, countries, pageSize, pageNumber, fields).execute();

        if (!response.isSuccessful()) {
            System.out.println("Error fetching barcodes: " + (response.errorBody() != null ? response.errorBody().string() : "Unknown error"));
            return;
        }

        ProductResponse productResponse = response.body();
        if (productResponse == null || productResponse.products == null) {
            System.out.println("No products found or empty response body.");
            return;
        }

        System.out.println("Fetching page " + pageNumber + " with " + pageSize + " items per page:");
        productResponse.products.forEach(product -> {
            if (product != null) {
                System.out.println("Barcode: " + product.code + ", Product: " + product.productName);
            }
        });
    }
}
