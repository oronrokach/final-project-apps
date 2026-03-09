package com.example.finalproject.controllers;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.R;
import com.example.finalproject.data.RecipeRepository; // MVC Import
import com.example.finalproject.models.Recipes;
import com.example.finalproject.utils.ImageUtils;
import com.example.finalproject.views.RecipeAdapter;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Random;

public class HomePage extends AppCompatActivity implements View.OnClickListener {

    // Visual parts of the screen (Buttons, Text, Lists)
    View btnCategoryItalian, btnCategoryDesserts, btnCategorySalads, btnCategoryStarters, btnCategoryMain;
    ImageButton dishOfTheDayButton;
    TextView dishOfTheDayNameTextView;
    EditText etSearch;
    RecyclerView rvSearchResults;

    // Lists to hold the recipe data
    RecipeAdapter searchAdapter;
    ArrayList<Recipes> allRecipesList;      // All recipes from the database
    ArrayList<Recipes> filteredRecipesList; // Only recipes that match the search

    // Tools to handle images and data
    ImageUtils imageUtils;
    RecipeRepository recipeRepository;

    Button btnTakePicture;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Make the app look good with the phone's top bars
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_page);

        // Start our tools
        imageUtils = new ImageUtils();
        recipeRepository = RecipeRepository.getInstance();

        // Connect the code to the XML visual parts
        initViews();

        // Setup the search result list
        rvSearchResults.setLayoutManager(new LinearLayoutManager(this));
        allRecipesList = new ArrayList<>();
        filteredRecipesList = new ArrayList<>();
        searchAdapter = new RecipeAdapter(this, filteredRecipesList);
        rvSearchResults.setAdapter(searchAdapter);

        // Download the data from the database
        loadAllRecipes();

        // Start listening to what the user types in the search box
        setupSearchListener();

        // Fix the screen padding for system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, 0);
            return insets;
        });



        // Setup the menu at the bottom
        setupBottomNavigation();
    }

    private void initViews() {
        // Connect search bar and results list
        etSearch = findViewById(R.id.etSearch);
        rvSearchResults = findViewById(R.id.rvSearchResults);

        // Connect "Dish of the Day" parts
        dishOfTheDayButton = findViewById(R.id.DishOfTheDayButton);
        dishOfTheDayNameTextView = findViewById(R.id.DishOfTheDayNameTextView);

        // Connect category buttons
        btnCategoryItalian = findViewById(R.id.btnCategoryItalian);
        btnCategoryDesserts = findViewById(R.id.btnCategoryDesserts);
        btnCategorySalads = findViewById(R.id.btnCategorySalads);
        btnCategoryStarters = findViewById(R.id.btnCategoryStarters);
        btnCategoryMain = findViewById(R.id.btnCategoryMain);

        // Set listeners so the app knows when buttons are clicked
        btnCategoryItalian.setOnClickListener(this);
        btnCategoryDesserts.setOnClickListener(this);
        btnCategorySalads.setOnClickListener(this);
        btnCategoryStarters.setOnClickListener(this);
        btnCategoryMain.setOnClickListener(this);



    }

    // This checks what the user is typing in real-time
    private void setupSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                filter(s.toString()); // Filter the list when text changes
            }
        });
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_home); // Highlight home icon
        bottomNavigationView.setOnNavigationItemSelectedListener(this::handleNavigationSelection);
    }

    // Get all recipes from the database (Repository)
    private void loadAllRecipes() {
        recipeRepository.getAllRecipes(new RecipeRepository.DataCallback() {
            @Override
            public void onDataReceived(ArrayList<Recipes> recipes) {
                // When data arrives, clear old list and add new recipes
                allRecipesList.clear();
                allRecipesList.addAll(recipes);
                // Choose one special recipe for today
                setDishOfTheDay();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(HomePage.this, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Pick a random recipe based on the current date
    private void setDishOfTheDay() {
        if (allRecipesList.isEmpty()) return;

        // Use the date to pick the same recipe for the whole day
        Calendar calendar = Calendar.getInstance();
        int dayOfYear = calendar.get(Calendar.DAY_OF_YEAR);
        int year = calendar.get(Calendar.YEAR);
        long seed = dayOfYear + (year * 1000L);

        Random dailyRandom = new Random(seed);
        int randomIndex = dailyRandom.nextInt(allRecipesList.size());
        Recipes dailyRecipe = allRecipesList.get(randomIndex);

        // Show the recipe name and image
        dishOfTheDayNameTextView.setText(dailyRecipe.getNameRecipe());
        if (dailyRecipe.getPicRecipe() != null && !dailyRecipe.getPicRecipe().isEmpty()) {
            Bitmap bitmap = imageUtils.convert64base(dailyRecipe.getPicRecipe());
            dishOfTheDayButton.setImageBitmap(bitmap);
        }

        // When user clicks the dish of the day, open its page
        dishOfTheDayButton.setOnClickListener(v -> {
            RecipePage.selectedRecipe = dailyRecipe;
            Intent intent = new Intent(HomePage.this, RecipePage.class);
            startActivity(intent);
        });
    }

    // Logic to find recipes that match the search text
    private void filter(String text) {
        filteredRecipesList.clear();
        if (text.isEmpty()) {
            rvSearchResults.setVisibility(View.GONE); // Hide list if search is empty
            return;
        }

        // Loop through all recipes and look for the name
        for (Recipes item : allRecipesList) {
            if (item.getNameRecipe().toLowerCase().contains(text.toLowerCase())) {
                filteredRecipesList.add(item);
            }
        }

        // Refresh the search list on screen
        searchAdapter.notifyDataSetChanged();
        rvSearchResults.setVisibility(filteredRecipesList.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onClick(View v) {
        // Check which category button was clicked and open the correct page
        if (v == btnCategoryItalian) openCategoryPage("Italian");
        else if (v == btnCategoryDesserts) openCategoryPage("Dessert");
        else if (v == btnCategorySalads) openCategoryPage("Salads");
        else if (v == btnCategoryStarters) openCategoryPage("Appetizers");
        else if (v == btnCategoryMain) openCategoryPage("Main Courses");




    }

    // Helper function to open the category screen with the category name
    private void openCategoryPage(String categoryName) {
        Intent intent = new Intent(HomePage.this, CategoryRecipes.class);
        intent.putExtra("CATEGORY_NAME", categoryName);
        startActivity(intent);
    }

    // Handle clicks on the bottom navigation menu
    private boolean handleNavigationSelection(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.nav_home) return true; // Already on Home

        Intent intent = null;
        if (itemId == R.id.nav_settings) intent = new Intent(this, Settings.class);
        else if (itemId == R.id.nav_aichef) intent = new Intent(this, AiPage.class);
        else if (itemId == R.id.nav_profile) intent = new Intent(this, Profile.class);

        if (intent != null) {
            startActivity(intent);
            finish();
            overridePendingTransition(0, 0); // Smooth screen change
            return true;
        }
        return false;
    }
}