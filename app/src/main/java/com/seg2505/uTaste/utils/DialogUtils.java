package com.seg2505.uTaste.utils;

import android.app.AlertDialog;
import android.content.Context;

import com.seg2505.uTaste.data.Ingredient;

public class DialogUtils {

    public static void showIngredientDetailsDialog(Context context, Ingredient ingredient) {
        String message =
                "Barcode: " + MiscUtils.formatOrNA(ingredient.getBarcodeId()) + "\n" +
                "\n -- Nutrients for 100g --\n"+
                "Carbohydrates: " + MiscUtils.formatOrNA(ingredient.getCarbohydrates(),"g") + "\n" +
                "Fat: " + MiscUtils.formatOrNA(ingredient.getFat(),"g") + "\n"+
                "Fibers: " + MiscUtils.formatOrNA(ingredient.getFibers(),"g") + "\n" +
                "Proteins: " + MiscUtils.formatOrNA(ingredient.getProteins(),"g") + "\n" +
                "Sugar: " + MiscUtils.formatOrNA(ingredient.getSugar(),"g") + "\n" +
                "Energy: " + MiscUtils.formatOrNA(ingredient.getEnergy()," kcal") + "\n" +
                "\n"+
                "Created: " + ingredient.getCreatedAt() + "\n" +
                "Modified: " + ingredient.getLastModified();

        new AlertDialog.Builder(context)
                .setTitle(ingredient.getName())
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}
