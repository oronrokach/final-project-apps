package com.example.finalproject.models;

import java.io.Serializable;

public class Recipes implements Serializable {
    // Member variables to store all recipe details
    private String picRecipe;         // Image as a Base64 string
    private String nameRecipe;        // Name of the dish
    private String timeRecipe;        // Cooking time (e.g., "45 min")
    private String difficultyRecipe;  // Difficulty level (Easy, Medium, Hard)
    private String amountRecipe;      // How many people it serves
    private String categoryRecipe;    // The food category (e.g., "Italian")
    private String IngredientsRecipe; // List of ingredients
    private String stepsRecipe;       // Cooking instructions
    private String creatorUid;        // The ID of the user who added the recipe

    // Empty constructor: Required by Firebase to convert database data into this Java object
    public Recipes() {
    }

    // Full constructor: Used when creating a new recipe to save to the database
    public Recipes(String picRecipe, String nameRecipe, String timeRecipe, String difficultyRecipe,
                   String amountRecipe, String categoryRecipe, String IngredientsRecipe,
                   String stepsRecipe, String creatorUid) {
        this.picRecipe = picRecipe;
        this.nameRecipe = nameRecipe;
        this.timeRecipe = timeRecipe;
        this.difficultyRecipe = difficultyRecipe;
        this.amountRecipe = amountRecipe;
        this.categoryRecipe = categoryRecipe;
        this.IngredientsRecipe = IngredientsRecipe;
        this.stepsRecipe = stepsRecipe;
        this.creatorUid = creatorUid;
    }

    // --- Getters and Setters ---
    // These methods allow the app to read and write the recipe data

    public String getPicRecipe() {
        return picRecipe;
    }

    public void setPicRecipe(String picRecipe) {
        this.picRecipe = picRecipe;
    }

    public String getNameRecipe() {
        return nameRecipe;
    }

    public void setNameRecipe(String nameRecipe) {
        this.nameRecipe = nameRecipe;
    }

    public String getStepsRecipe() {
        return stepsRecipe;
    }

    public void setStepsRecipe(String stepsRecipe) {
        this.stepsRecipe = stepsRecipe;
    }

    public String getDifficultyRecipe() {
        return difficultyRecipe;
    }

    public void setDifficultyRecipe(String difficultyRecipe) {
        this.difficultyRecipe = difficultyRecipe;
    }

    public String getAmountRecipe() {
        return amountRecipe;
    }

    public void setAmountRecipe(String amountRecipe) {
        this.amountRecipe = amountRecipe;
    }

    public String getIngredientsRecipe() {
        return IngredientsRecipe;
    }

    public void setIngredientsRecipe(String IngredientsRecipe) {
        this.IngredientsRecipe = IngredientsRecipe;
    }

    public String getCategoryRecipe() {
        return categoryRecipe;
    }

    public void setCategoryRecipe(String categoryRecipe) {
        this.categoryRecipe = categoryRecipe;
    }

    public String getTimeRecipe() {
        return timeRecipe;
    }

    public void setTimeRecipe(String timeRecipe) {
        this.timeRecipe = timeRecipe;
    }

    public String getCreatorUid() {
        return creatorUid;
    }

    public void setCreatorUid(String creatorUid) {
        this.creatorUid = creatorUid;
    }
}
