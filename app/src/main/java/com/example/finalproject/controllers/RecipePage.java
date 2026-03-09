package com.example.finalproject.controllers;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.finalproject.R;

import com.example.finalproject.models.Recipes;
import com.example.finalproject.utils.ImageUtils;

public class RecipePage extends AppCompatActivity implements View.OnClickListener {

    // This variable holds the recipe we want to show (shared between screens)
    public static Recipes selectedRecipe;

    // UI parts to show the recipe details
    TextView tvName, tvTime, tvIngredients, tvSteps, tvDifficulty, tvAmount;
    ImageView ivImage;
    ImageButton btnBack;

    // Tool to handle pictures
    ImageUtils imageUtils;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_page);
        EdgeToEdge.enable(this);

        imageUtils = new ImageUtils();

        // Connect the Java variables to the XML visual parts
        tvName = findViewById(R.id.tvFullName);
        tvTime = findViewById(R.id.tvFullTime);
        tvDifficulty = findViewById(R.id.tvFullDifficulty);
        tvAmount = findViewById(R.id.tvFullAmount);
        tvIngredients = findViewById(R.id.tvFullIngredients);
        tvSteps = findViewById(R.id.tvFullSteps);
        ivImage = findViewById(R.id.ivFullImage);
        btnBack = findViewById(R.id.btnBack);

        // Make the back button clickable
        btnBack.setOnClickListener(this);

        // Check if we have a recipe to show
        if (selectedRecipe != null) {
            // Set the basic text information
            tvName.setText(selectedRecipe.getNameRecipe());
            tvTime.setText(selectedRecipe.getTimeRecipe());
            tvDifficulty.setText(selectedRecipe.getDifficultyRecipe());
            tvAmount.setText(selectedRecipe.getAmountRecipe());

            // Make the ingredients look like a clean list with dots (•)
            formatIngredientsList(selectedRecipe.getIngredientsRecipe());

            // Make the steps look like a numbered list (1, 2, 3...)
            formatStepsList(selectedRecipe.getStepsRecipe());

            // Load and show the recipe image
            String imageBase64 = selectedRecipe.getPicRecipe();
            if (imageBase64 != null && !imageBase64.isEmpty()) {
                Bitmap bitmap = imageUtils.convert64base(imageBase64);
                ivImage.setImageBitmap(bitmap);
            }
        }
    }

    /**
     * This function takes a long text and adds dots (•) before each line
     */
    private void formatIngredientsList(String rawData) {
        if (rawData == null || rawData.isEmpty()) return;

        String[] lines = rawData.split("\n"); // Split the text by lines
        StringBuilder sb = new StringBuilder();

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                sb.append("•  ").append(line.trim()).append("\n"); // Add a dot
            }
        }
        tvIngredients.setText(sb.toString().trim());
    }

    /**
     * This function takes a long text and adds numbers (1, 2...) before each line
     */
    private void formatStepsList(String rawData) {
        if (rawData == null || rawData.isEmpty()) return;

        String[] lines = rawData.split("\n");
        StringBuilder sb = new StringBuilder();
        int count = 1;

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                sb.append(count).append(".  ").append(line.trim()).append("\n\n"); // Add number
                count++;
            }
        }
        tvSteps.setText(sb.toString().trim());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clear the memory when we close this page
        selectedRecipe = null;
    }

    @Override
    public void onClick(View v) {
        // Go back to the previous screen when clicking the back button
        if(v == btnBack){
            finish();
        }
    }
}