package com.example.finalproject.controllers;

import android.app.Activity;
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
import java.util.Arrays;

public class EditRecipe extends AppCompatActivity implements View.OnClickListener, AdapterView.OnItemSelectedListener {

    // Tools for the database and the user
    RecipeRepository recipeRepository;
    AuthRepository authRepository;
    FirebaseUser currentUser;

    // UI elements (boxes to type in and buttons)
    EditText etName, etTime, etAmount, etIngredients, etSteps;
    Button btnSaveChanges, btnDeleteRecipe;
    ImageButton backBtn, imageButtonRecipe;
    Spinner spinnerCategory, spinnerDifficulty;

    // Image helpers
    ImageUtils imageUtils;
    String base64Image = "";
    private String[] categoriesList = { "Italian", "Dessert", "Salads", "Appetizers", "Main Courses" };
    private String[] difficultiesList = {"Easy", "Medium", "Hard"};
    String selectedCategory;
    Recipes currentRecipe; // The recipe we are editing
    String originalRecipeName; // Saving the old name to find it in the database

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_recipe);
        EdgeToEdge.enable(this);

        // Start tools
        imageUtils = new ImageUtils();
        recipeRepository = RecipeRepository.getInstance();
        authRepository = AuthRepository.getInstance();
        currentUser = authRepository.getCurrentUser();

        // Connect UI to code
        initViews();

        // Check if we received recipe data from the previous screen
        if (getIntent().hasExtra("recipe_data")) {
            currentRecipe = (Recipes) getIntent().getSerializableExtra("recipe_data");
            populateFields(); // Put the recipe data into the text boxes
        }
    }

    private void initViews() {
        // Connect all text boxes
        etName = findViewById(R.id.Name);
        etTime = findViewById(R.id.Time);
        etAmount = findViewById(R.id.Amount);
        etIngredients = findViewById(R.id.Ingredients);
        etSteps = findViewById(R.id.Steps);

        // Connect all buttons
        btnSaveChanges = findViewById(R.id.CreateButton);
        btnDeleteRecipe = findViewById(R.id.btnDeleteRecipe);
        backBtn = findViewById(R.id.back);
        imageButtonRecipe = findViewById(R.id.imageButtonRecipe);

        // Setup clicking for all buttons
        btnSaveChanges.setOnClickListener(this);
        btnDeleteRecipe.setOnClickListener(this);
        backBtn.setOnClickListener(this);
        imageButtonRecipe.setOnClickListener(this);
        etTime.setOnClickListener(v -> showTimePicker());

        // Setup the Category list (Spinner)
        spinnerCategory = findViewById(R.id.Category);
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoriesList);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(catAdapter);
        spinnerCategory.setOnItemSelectedListener(this);

        // Setup the Difficulty list (Spinner)
        spinnerDifficulty = findViewById(R.id.DifficultySpinner);
        ArrayAdapter<String> diffAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, difficultiesList);
        diffAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(diffAdapter);
    }

    // Opens a small clock to choose time
    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String timeStr = "";
            if (hourOfDay > 0) timeStr += hourOfDay + " hr ";
            if (minute > 0) timeStr += minute + " min";
            etTime.setText(timeStr.trim());
            etTime.setError(null);
        }, 0, 45, true);
        timePickerDialog.show();
    }

    // Takes the recipe data and puts it inside the screen fields
    private void populateFields() {
        if (currentRecipe == null) return;

        // Remember the original name so we can find it in the database later
        originalRecipeName = currentRecipe.getNameRecipe();

        // Fill text fields with existing recipe data
        etName.setText(currentRecipe.getNameRecipe());
        etTime.setText(currentRecipe.getTimeRecipe());
        etAmount.setText(currentRecipe.getAmountRecipe());
        etIngredients.setText(currentRecipe.getIngredientsRecipe());
        etSteps.setText(currentRecipe.getStepsRecipe());

        // Load the image from the recipe object
        base64Image = currentRecipe.getPicRecipe();
        if (base64Image != null && !base64Image.isEmpty()) {
            // Convert the image string back to a real picture
            Bitmap bitmap = imageUtils.convert64base(base64Image);
            imageButtonRecipe.setImageBitmap(bitmap);
        }
    }

    // Check if the user filled all the required boxes
    private boolean validateInput() {
        boolean isValid = true;
        if (etName.getText().toString().trim().isEmpty()) { etName.setError("Required"); isValid = false; }
        if (etTime.getText().toString().trim().isEmpty()) { etTime.setError("Required"); isValid = false; }
        if (etAmount.getText().toString().trim().isEmpty()) { etAmount.setError("Required"); isValid = false; }
        if (etIngredients.getText().toString().trim().isEmpty()) { etIngredients.setError("Required"); isValid = false; }
        if (etSteps.getText().toString().trim().isEmpty()) { etSteps.setError("Required"); isValid = false; }
        return isValid;
    }

    // Sends the updated recipe data to the database
    private void updateRecipe() {
        if (!validateInput()) return;

        btnSaveChanges.setEnabled(false); // Disable button to prevent double clicks

        // Create a new recipe object with the new data
        Recipes updatedRecipe = new Recipes(
                base64Image,
                etName.getText().toString().trim(),
                etTime.getText().toString().trim(),
                spinnerDifficulty.getSelectedItem().toString(),
                etAmount.getText().toString().trim(),
                selectedCategory,
                etIngredients.getText().toString().trim(),
                etSteps.getText().toString().trim(),
                currentUser.getUid()
        );

        // Save the changes in the repository
        recipeRepository.saveRecipe(updatedRecipe, originalRecipeName, new RecipeRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(EditRecipe.this, "Updated!", Toast.LENGTH_SHORT).show();
                finish(); // Close this page and go back
            }
            @Override
            public void onError(String message) {
                btnSaveChanges.setEnabled(true);
                Toast.makeText(EditRecipe.this, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v == backBtn) finish();
        else if (v == imageButtonRecipe) showImageSourceDialog();
        else if (v == btnSaveChanges) updateRecipe();
        else if (v == btnDeleteRecipe) confirmDelete(); // Show "Are you sure?" box
    }

    // Ask the user if they are sure they want to delete
    private void confirmDelete() {
        new AlertDialog.Builder(this).setTitle("Delete").setMessage("Are you sure?")
                .setPositiveButton("Yes", (d, w) -> deleteRecipe()).setNegativeButton("No", null).show();
    }

    // Deletes the recipe from the database
    private void deleteRecipe() {
        recipeRepository.deleteRecipe(originalRecipeName, new RecipeRepository.ActionCallback() {
            @Override
            public void onSuccess() { finish(); }
            @Override
            public void onError(String m) { Toast.makeText(EditRecipe.this, m, Toast.LENGTH_SHORT).show(); }
        });
    }

    // Opens a menu to choose Camera or Gallery for the photo
    private void showImageSourceDialog() {
        String[] options = {"Camera", "Gallery"};
        new AlertDialog.Builder(this).setItems(options, (dialog, which) -> {
            if (which == 0) openCamera(); else openGallery();
        }).show();
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(intent);
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    // Handles result from Camera
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bitmap bitmap = (Bitmap) result.getData().getExtras().get("data");
                    Bitmap resizedBitmap = imageUtils.getResizedBitmap(bitmap, 500);
                    imageButtonRecipe.setImageBitmap(resizedBitmap);
                    base64Image = imageUtils.convertTo64Base(resizedBitmap);
                }
            });

    // Handles result from Gallery
    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), result.getData().getData());
                        Bitmap resizedBitmap = imageUtils.getResizedBitmap(bitmap, 500);
                        imageButtonRecipe.setImageBitmap(resizedBitmap);
                        base64Image = imageUtils.convertTo64Base(resizedBitmap);
                    } catch (IOException e) { e.printStackTrace(); }
                }
            });

    // When the user picks a category from the list
    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        selectedCategory = parent.getItemAtPosition(position).toString();
    }
    @Override public void onNothingSelected(AdapterView<?> parent) {}
}