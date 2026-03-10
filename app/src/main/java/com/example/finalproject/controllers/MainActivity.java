package com.example.finalproject.controllers;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.finalproject.R;
import com.example.finalproject.data.AuthRepository; // MVC: ייבוא הרפוזיטורי
import com.example.finalproject.models.Users;
import com.example.finalproject.utils.ImageUtils;

import java.io.IOException;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    // --- Saved Data Settings ---
    public static final String PREF_NAME = "UserLoginPrefs"; // Name of the file that saves login status
    public static final String IS_LOGGED_IN = "isLoggedIn"; // Key to check if user is logged in
    public static final String USER_UID = "userUid"; // Key to save the user's unique ID

    // Tools for user login and images
    private AuthRepository authRepository; // Handles login/register logic
    Dialog d; // The popup window for registration

    // Register screen elements
    Button singUpRegister;
    EditText emailRegister, passwordRegister, FullNameRegister, BirthDateRegister, PhoneNumberRegister;
    ImageButton imageButtonProfile; // Button to pick a profile picture
    Bitmap profileBitmap = null; // Holds the actual picture
    ImageUtils imageUtils = new ImageUtils(); // Tool to convert images to text

    // Login screen elements
    EditText passwordLogin, emailLogin;
    Button signUpLogin, LoginLogin;
    SharedPreferences sp; // Local memory to remember the user

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // create Notification Channel
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationChannel channel = new android.app.NotificationChannel(
                    "DailyRecipeChannel",
                    "Daily Recipe Notifications",
                    android.app.NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications for daily recipe updates");
            android.app.NotificationManager notificationManager = getSystemService(android.app.NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }




        // Start the Auth tool
        authRepository = AuthRepository.getInstance();
        // Load the local memory (SharedPreferences)
        sp = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // Check if the user is already logged in
        if (sp.getBoolean(IS_LOGGED_IN, false) && authRepository.getCurrentUser() != null) {
            // If yes, skip this screen and go to Home Page
            startActivity(new Intent(MainActivity.this, HomePage.class));
            finish();
            return;
        }

        // Setup the screen look
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Fix screen spacing
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Connect Login UI parts to Java
        passwordLogin = findViewById(R.id.passwordLogin);
        emailLogin = findViewById(R.id.emailLogin);
        signUpLogin = findViewById(R.id.signUpLogin);
        LoginLogin = findViewById(R.id.LoginLogin);

        // Set click listeners
        signUpLogin.setOnClickListener(this);
        LoginLogin.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        // Handle all clicks on the screen
        if (v == LoginLogin) {
            handleLogin(); // Try to log in
        } else if (v == signUpLogin) {
            openDialog(); // Open the register popup
        } else if (v == singUpRegister) {
            registerUser(); // Create a new user account
        } else if (v == imageButtonProfile) {
            showImageSourceDialog(); // Choose camera or gallery for profile pic
        }
    }

    // Process the Login button click
    private void handleLogin() {
        String email = emailLogin.getText().toString().trim();
        String password = passwordLogin.getText().toString().trim();

        // Check if the input is okay (valid)
        if (!validateInput(email, password)) {
            return; // Stop if there is a mistake
        }

        // Ask the repository to log in the user
        authRepository.login(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String uid) {
                // Save login status to local memory
                SharedPreferences.Editor editor = sp.edit();
                editor.putBoolean(IS_LOGGED_IN, true);
                editor.putString(USER_UID, uid);
                editor.apply();

                //add alarm to 8 on the morning
                com.example.finalproject.utils.AlarmHelper.scheduleDaily(MainActivity.this, 8, 0);

                Toast.makeText(MainActivity.this, "Login success", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, HomePage.class));
                finish();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(MainActivity.this, "User Not Found", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Check if email and password are valid
    private boolean validateInput(String email, String password) {
        boolean isValid = true;

        if (email.isEmpty()) {
            emailLogin.setError("Email is required");
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLogin.setError("Please enter a valid email address");
            isValid = false;
        }

        if (password.isEmpty()) {
            passwordLogin.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            passwordLogin.setError("Password must be at least 6 characters");
            isValid = false;
        }

        return isValid;
    }

    // Process the Register button click
    private void registerUser() {
        String email = emailRegister.getText().toString().trim();
        String password = passwordRegister.getText().toString().trim();
        String fullName = FullNameRegister.getText().toString().trim();
        String birthDate = BirthDateRegister.getText().toString().trim();
        String phoneNumber = PhoneNumberRegister.getText().toString().trim();

        // Check if registration details are okay
        if (!validateRegistrationInput(fullName, email, password, birthDate, phoneNumber)) {
            return;
        }

        // Convert the profile picture to a text string (Base64)
        String imageBase64 = "";
        if (profileBitmap != null) {
            imageBase64 = imageUtils.convertTo64Base(profileBitmap);
        }

        // Create a new User object
        Users user = new Users(fullName, email, password, birthDate, phoneNumber, imageBase64);

        // Turn off button during loading
        singUpRegister.setEnabled(false);

        // Ask repository to create the user in Firebase
        authRepository.register(email, password, user, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(String uid) {
                // Remember user locally
                SharedPreferences.Editor editor = sp.edit();
                editor.putBoolean(IS_LOGGED_IN, true);
                editor.putString(USER_UID, uid);
                editor.apply();

                Toast.makeText(MainActivity.this, "User created successfully", Toast.LENGTH_SHORT).show();
                if (d != null) d.dismiss(); // Close register popup

                startActivity(new Intent(MainActivity.this, HomePage.class));
                finish();
            }

            @Override
            public void onError(String message) {
                singUpRegister.setEnabled(true);
                Toast.makeText(MainActivity.this, "Error: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Helper to check registration data (Full name, phone, etc.)
    private boolean validateRegistrationInput(String fullName, String email, String password, String birthDate, String phoneNumber) {
        boolean isValid = true;

        // Check Full Name
        if (fullName.isEmpty()) {
            FullNameRegister.setError("Full name is required");
            isValid = false;
        } else {
            String[] words = fullName.trim().split("\\s+");
            if (words.length < 2) {
                FullNameRegister.setError("Please enter at least first and last name");
                isValid = false;
            }
        }

        // Check Email
        if (email.isEmpty()) {
            emailRegister.setError("Email is required");
            isValid = false;
        }

        // Check Password (min 6 chars)
        if (password.length() < 6) {
            passwordRegister.setError("Password too short");
            isValid = false;
        }

        return isValid;
    }

    // Opens the Register popup (Dialog)
    private void openDialog() {
        d = new Dialog(this);
        d.setContentView(R.layout.register); // Load the register layout
        d.setTitle("Register");

        // Connect popup UI to Java
        FullNameRegister = d.findViewById(R.id.FullNameRegister);
        BirthDateRegister = d.findViewById(R.id.BirthDateRegister);

        // Show a date picker when clicking birth date
        BirthDateRegister.setFocusable(false);
        BirthDateRegister.setOnClickListener(v -> showDatePicker(BirthDateRegister));

        PhoneNumberRegister = d.findViewById(R.id.PhoneNumberRegister);
        emailRegister = d.findViewById(R.id.emailRegister);
        passwordRegister = d.findViewById(R.id.passwordRegister);
        singUpRegister = d.findViewById(R.id.signUpRegister);
        imageButtonProfile = d.findViewById(R.id.imageButtonProfile);

        // Set click listeners inside the popup
        singUpRegister.setOnClickListener(this);
        imageButtonProfile.setOnClickListener(this);

        profileBitmap = null; // Clear old image
        d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT)); // Set style
        d.show();
    }

    // Opens a small calendar to pick a date
    private void showDatePicker(EditText dateField) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String date = String.format("%02d/%02d/%d", selectedDay, (selectedMonth + 1), selectedYear);
                    dateField.setText(date);
                }, year, month, day);
        datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis()); // Can't pick future date
        datePickerDialog.show();
    }

    // Popup to choose Camera or Gallery for profile picture
    private void showImageSourceDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Image Source");
        builder.setItems(new CharSequence[]{"Camera", "Gallery"}, (dialog, which) -> {
            if (which == 0) openCamera();
            else openGallery();
        });
        builder.show();
    }


    private void openGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        getGalleryActivityResultLauncher.launch(intent);
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        getPicActivityResultLauncher.launch(intent);
    }

    // Updated Gallery Activity Result Launcher in MainActivity.java
    private final ActivityResultLauncher<Intent> getGalleryActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    try {
                        // 1. Load the original bitmap from the gallery URI
                        Bitmap originalBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);

                        // 2. Resize the image to 500 pixels to optimize Firebase storage
                        profileBitmap = imageUtils.getResizedBitmap(originalBitmap, 500);

                        // 3. Display the resized image on the profile button
                        imageButtonProfile.setImageBitmap(profileBitmap);
                    } catch (IOException e) {
                        Toast.makeText(MainActivity.this, "Error loading image", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    // Updated Camera Activity Result Launcher in MainActivity.java
    private final ActivityResultLauncher<Intent> getPicActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();

                    // 1. Get the thumbnail bitmap from the camera extras
                    Bitmap originalBitmap = (Bitmap) extras.get("data");

                    // 2. Resize to 500 pixels to maintain database performance
                    profileBitmap = imageUtils.getResizedBitmap(originalBitmap, 500);

                    // 3. Display the resized image on the profile button
                    imageButtonProfile.setImageBitmap(profileBitmap);
                }
            }
    );
















}