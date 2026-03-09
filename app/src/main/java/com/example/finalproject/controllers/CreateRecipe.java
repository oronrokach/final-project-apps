package com.example.finalproject.controllers;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.finalproject.R;
import com.example.finalproject.data.AuthRepository;
import com.example.finalproject.data.RecipeRepository;
import com.example.finalproject.models.Recipes;
import com.example.finalproject.utils.ImageUtils;
import com.google.firebase.auth.FirebaseUser;

import java.io.IOException;

public class CreateRecipe extends AppCompatActivity implements View.OnClickListener, AdapterView.OnItemSelectedListener {

    // Tools to handle data and the user
    RecipeRepository recipeRepository;
    AuthRepository authRepository;
    FirebaseUser currentUser;

    // UI elements like text boxes, lists, and buttons
    EditText Name, Time, Amount, Ingredients, Steps;
    Spinner categorySpinner, difficultySpinner;
    Button CreateButton;
    ImageButton imageButtonRecipe, back;

    // Variables to hold the recipe image
    Bitmap recipeBitmap;
    String base64Image = ""; // The image saved as a long string of text
    String selectedCategory = "";
    ImageUtils imageUtils; // A helper to resize and convert images

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_recipe);
        EdgeToEdge.enable(this);

        // Initialize our tools and get the current user
        imageUtils = new ImageUtils();
        recipeRepository = RecipeRepository.getInstance();
        authRepository = AuthRepository.getInstance();
        currentUser = authRepository.getCurrentUser();

        // Connect all UI parts to the code
        initViews();
    }

    private void initViews() {
        // Connect EditText fields
        Name = findViewById(R.id.Name);
        Time = findViewById(R.id.Time);
        Amount = findViewById(R.id.Amount);
        Ingredients = findViewById(R.id.Ingredients);
        Steps = findViewById(R.id.Steps);

        // Connect buttons
        imageButtonRecipe = findViewById(R.id.ImageButtonRecipe);
        back = findViewById(R.id.back);
        CreateButton = findViewById(R.id.CreateButton);

        // Setup the Category list (Spinner)
        categorySpinner = findViewById(R.id.categorySpinner);
        String[] categories = {"Italian", "Dessert", "Salads", "Appetizers", "Main Courses"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(catAdapter);
        categorySpinner.setOnItemSelectedListener(this); // Listen for user choice

        // Setup the Difficulty list (Spinner)
        difficultySpinner = findViewById(R.id.DifficultySpinner);
        String[] difficulties = {"Easy", "Medium", "Hard"};
        ArrayAdapter<String> diffAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, difficulties);
        diffAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        difficultySpinner.setAdapter(diffAdapter);

        // Set click listeners for the buttons
        imageButtonRecipe.setOnClickListener(this);
        back.setOnClickListener(this);
        CreateButton.setOnClickListener(this);
        // Show a clock when clicking the Time box
        Time.setOnClickListener(v -> showTimePicker());
    }

    // Opens a small clock window to pick time
    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String timeStr = "";
            if (hourOfDay > 0) timeStr += hourOfDay + " hr ";
            if (minute > 0) timeStr += minute + " min";
            if (timeStr.isEmpty()) timeStr = "0 min";
            Time.setText(timeStr.trim());
            Time.setError(null); // Clear error message if it exists
        }, 0, 30, true);
        timePickerDialog.setTitle("Select Preparation Time");
        timePickerDialog.show();
    }

    @Override
    public void onClick(View v) {
        // Check which button was clicked
        if (v.getId() == R.id.back) {
            finish(); // Close this page
        } else if (v.getId() == R.id.ImageButtonRecipe) {
            showImageSourceDialog(); // Ask for Gallery or Camera
        } else if (v.getId() == R.id.CreateButton) {
            saveRecipe(); // Save to database
        }
    }

    // Check if all boxes are filled
    private boolean validateInput(String name, String time, String amount, String ingredients, String steps) {
        boolean isValid = true;
        if (name.isEmpty()) { Name.setError("Required"); isValid = false; }
        if (time.isEmpty()) { Time.setError("Required"); isValid = false; }
        if (amount.isEmpty()) { Amount.setError("Required"); isValid = false; }
        if (ingredients.isEmpty()) { Ingredients.setError("Required"); isValid = false; }
        if (steps.isEmpty()) { Steps.setError("Required"); isValid = false; }

        // Must pick an image
        if (base64Image.isEmpty()) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
            isValid = false;
        }
        return isValid;
    }

    // Prepares and saves the new recipe
    private void saveRecipe() {
        // Get text from all fields
        String nameTxt = Name.getText().toString().trim();
        String timeTxt = Time.getText().toString().trim();
        String amountTxt = Amount.getText().toString().trim();
        String difficultyTxt = difficultySpinner.getSelectedItem().toString();
        String ingredientsTxt = Ingredients.getText().toString().trim();
        String stepsTxt = Steps.getText().toString().trim();

        // Stop if something is missing
        if (!validateInput(nameTxt, timeTxt, amountTxt, ingredientsTxt, stepsTxt)) {
            return;
        }

        // Disable button so the user doesn't click twice
        CreateButton.setEnabled(false);
        // Create a new Recipe object
        Recipes recipe = new Recipes(base64Image, nameTxt, timeTxt, difficultyTxt, amountTxt, selectedCategory, ingredientsTxt, stepsTxt, currentUser.getUid());

        // Save to the database
        recipeRepository.saveRecipe(recipe, null, new RecipeRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(CreateRecipe.this, "Recipe Shared!", Toast.LENGTH_SHORT).show();
                finish(); // Close page
            }

            @Override
            public void onError(String message) {
                CreateButton.setEnabled(true); // Let user try again
                Toast.makeText(CreateRecipe.this, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Opens a popup to choose Camera or Gallery
    private void showImageSourceDialog() {
        String[] options = {"Camera", "Gallery"};
        new AlertDialog.Builder(this).setTitle("Select Image").setItems(options, (dialog, which) -> {
            if (which == 0) openCamera(); else openGallery();
        }).show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(intent);
    }

    // Handles the image coming back from the Gallery
    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    try {
                        // Get image, resize it, and convert to string (Base64)
                        recipeBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                        Bitmap resizedBitmap = imageUtils.getResizedBitmap(recipeBitmap, 500);
                        imageButtonRecipe.setImageBitmap(resizedBitmap);
                        base64Image = imageUtils.convertTo64Base(resizedBitmap);
                    } catch (IOException e) { e.printStackTrace(); }
                }
            });

    // Handles the image coming back from the Camera
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    // Get the small photo from the camera
                    recipeBitmap = (Bitmap) result.getData().getExtras().get("data");
                    Bitmap resizedBitmap = imageUtils.getResizedBitmap(recipeBitmap, 500);
                    imageButtonRecipe.setImageBitmap(resizedBitmap);
                    base64Image = imageUtils.convertTo64Base(resizedBitmap);
                }
            });

    // When a category is picked from the Spinner
    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        selectedCategory = parent.getItemAtPosition(position).toString();
    }

    @Override public void onNothingSelected(AdapterView<?> parent) {}
}