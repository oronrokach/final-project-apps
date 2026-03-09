package com.example.finalproject.controllers;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.R;
import com.example.finalproject.data.RecipeRepository; // MVC
import com.example.finalproject.models.Recipes;
import com.example.finalproject.views.RecipeAdapter;

import java.util.ArrayList;

public class CategoryRecipes extends AppCompatActivity implements View.OnClickListener {

    // Global variables for the screen
    RecyclerView recyclerView;
    RecipeAdapter adapter;
    ArrayList<Recipes> list;
    TextView tvTitle;
    ImageButton btnBack;
    RecipeRepository recipeRepository; // This handles the data (MVC pattern)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_recipes);
        EdgeToEdge.enable(this);
   
        // Initialize the Repository to get data
        recipeRepository = RecipeRepository.getInstance();

        // Get the category name sent from the previous screen
        String category = getIntent().getStringExtra("CATEGORY_NAME");

        // Find the title text and show the category name
        tvTitle = findViewById(R.id.tvCategoryTitle);
        tvTitle.setText(category);

        // Setup the RecyclerView to show a list
        recyclerView = findViewById(R.id.recyclerViewRecipes);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Create an empty list and connect it to the adapter
        list = new ArrayList<>();
        adapter = new RecipeAdapter(this, list);
        recyclerView.setAdapter(adapter);

        // Find the back button and set a click listener
        btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(this);

        // Go and get the recipes from the database
        getDataFromRepository(category);
    }

    // Function to get recipes filtered by category
    private void getDataFromRepository(String categoryToFilter) {
        // Ask the repository for data
        recipeRepository.getRecipesByCategory(categoryToFilter, new RecipeRepository.DataCallback() {
            @Override
            public void onDataReceived(ArrayList<Recipes> recipes) {
                // If data comes back, clear the old list and add the new recipes
                list.clear();
                list.addAll(recipes);
                // Tell the adapter to refresh the screen
                adapter.notifyDataSetChanged();

                // If the list is empty, show a message to the user
                if (list.isEmpty()) {
                    Toast.makeText(CategoryRecipes.this, "No recipes found for " + categoryToFilter, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String message) {
                // If there is an error, show a message
                Toast.makeText(CategoryRecipes.this, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onClick(View v) {
        // If the user clicks the back button, close this screen
        if(v == btnBack){
            finish();
        }
    }
}