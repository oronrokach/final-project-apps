package com.example.finalproject.controllers;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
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
import com.example.finalproject.data.AuthRepository; // MVC Import
import com.example.finalproject.data.RecipeRepository; // MVC Import
import com.example.finalproject.models.Recipes;
import com.example.finalproject.models.Users;
import com.example.finalproject.utils.ImageUtils;
import com.example.finalproject.views.RecipeAdapter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;

public class Profile extends AppCompatActivity {

    // Tools to get data from the database
    AuthRepository authRepository;
    RecipeRepository recipeRepository;

    FirebaseUser currentUser; // The person currently using the app

    // UI parts to show text, image, and the list
    TextView tvFullNameProfile, tvEmailProfile;
    ImageView ivProfileImage;
    RecyclerView rvMyRecipes;

    // List and tool to show recipes and handle pictures
    RecipeAdapter recipeAdapter;
    ArrayList<Recipes> myRecipesList;
    ImageUtils imageUtils;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        EdgeToEdge.enable(this);


        // 1. Start the data tools
        authRepository = AuthRepository.getInstance();
        recipeRepository = RecipeRepository.getInstance();
        currentUser = authRepository.getCurrentUser();
        imageUtils = new ImageUtils();

        // If no one is logged in, send them back to the Login screen
        if (currentUser == null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        // 2. Connect the Java variables to the XML screen parts
        tvFullNameProfile = findViewById(R.id.tvFullNameProfile);
        tvEmailProfile = findViewById(R.id.tvEmailProfile);
        ivProfileImage = findViewById(R.id.ivProfileImage);
        rvMyRecipes = findViewById(R.id.rvMyRecipes);

        // 3. Setup the list (RecyclerView)
        rvMyRecipes.setHasFixedSize(false);
        rvMyRecipes.setLayoutManager(new LinearLayoutManager(this));
        myRecipesList = new ArrayList<>();
        // The 'true' here means this list is for "My Recipes" (maybe shows edit/delete)
        recipeAdapter = new RecipeAdapter(this, myRecipesList, true);
        rvMyRecipes.setAdapter(recipeAdapter);

        // 4. Start loading the user's information
        loadUserProfileData();

        // 5. Setup the menu buttons at the bottom
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_profile); // Highlight profile icon
        bottomNavigationView.setOnNavigationItemSelectedListener(this::handleNavigationSelection);
    }

    // This gets the user's name and picture from the database
    private void loadUserProfileData() {
        // Show the email from the login info
        tvEmailProfile.setText(currentUser.getEmail());

        // Ask the database for the user's full name and profile photo
        authRepository.getUserData(currentUser.getUid(), new AuthRepository.UserDataCallback() {
            @Override
            public void onUserReceived(Users user) {
                // Show the name on screen
                tvFullNameProfile.setText(user.getFullNameUsers());

                // If the user has a picture, convert and show it
                String imageBase64 = user.getProfilePicBase64();
                if (imageBase64 != null && !imageBase64.isEmpty()) {
                    Bitmap bitmap = imageUtils.convert64base(imageBase64);
                    ivProfileImage.setImageBitmap(bitmap);
                } else {
                    // If no picture, show a default icon
                    ivProfileImage.setImageResource(R.drawable.ic_launcher_foreground);
                }

                // Now that we know who the user is, load their recipes
                loadMyRecipes();
            }

            @Override
            public void onError(String message) {
                tvFullNameProfile.setText("User Not Found");
                loadMyRecipes(); // Try to load recipes anyway
            }
        });
    }

    // This gets only the recipes that THIS user created
    private void loadMyRecipes() {
        recipeRepository.getRecipesByUser(currentUser.getUid(), new RecipeRepository.DataCallback() {
            @Override
            public void onDataReceived(ArrayList<Recipes> recipes) {
                // Clear the old list and add the new data
                myRecipesList.clear();
                myRecipesList.addAll(recipes);
                // Refresh the list on the screen
                recipeAdapter.notifyDataSetChanged();

                // If the user hasn't made any recipes yet, tell them
                if (myRecipesList.isEmpty()) {
                    Toast.makeText(Profile.this, "You have no recipes", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(Profile.this, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Logic for moving between app pages using the bottom menu
    private boolean handleNavigationSelection(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.nav_profile) return true; // Already on profile

        Intent intent = null;
        if (itemId == R.id.nav_settings) intent = new Intent(this, Settings.class);
        else if (itemId == R.id.nav_aichef) intent = new Intent(this, AiPage.class);
        else if (itemId == R.id.nav_home) intent = new Intent(this, HomePage.class);

        if (intent != null) {
            startActivity(intent);
            finish();
            overridePendingTransition(0, 0); // Open immediately without animation
            return true;
        }
        return false;
    }
}