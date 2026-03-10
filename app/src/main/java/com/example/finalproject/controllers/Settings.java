package com.example.finalproject.controllers;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.finalproject.R;
import com.example.finalproject.data.AuthRepository; // MVC
import com.example.finalproject.models.Users;
import com.example.finalproject.utils.ImageUtils;
import com.example.finalproject.utils.MusicService;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.IOException;

public class Settings extends AppCompatActivity implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {

    // Buttons and Switch (Toggle)
    Button LogOutSettings, aboutSettings, createRecipe;
    Switch HomwPageService; // This switch turns the music on/off

    // Tools for login and memory
    AuthRepository authRepository;
    SharedPreferences sp;
    private static final String PREF_NAME = "UserLoginPrefs";
    private static final String IS_LOGGED_IN = "isLoggedIn";


    //Edit profile
    Button btnEditProfile;
    ImageUtils imageUtils;
    Bitmap profileBitmap;
    String base64Image = "";
    ImageButton dialogImageButton;
    TextView text1, text2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        // Start the login tool and get local memory
        authRepository = AuthRepository.getInstance();
        sp = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // Fix screen spacing and connect UI parts to code
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);

            // Find all buttons and the switch by their ID
            LogOutSettings = findViewById(R.id.LogOutSettings);
            aboutSettings = findViewById(R.id.aboutSettings);
            HomwPageService = findViewById(R.id.HomwPageService);
            createRecipe = findViewById(R.id.createRecipe);

            // Setup listeners (What happens when we click or move the switch)
            HomwPageService.setOnCheckedChangeListener(this);
            LogOutSettings.setOnClickListener(this);
            aboutSettings.setOnClickListener(this);
            createRecipe.setOnClickListener(this);

            //Edit profile
            btnEditProfile = findViewById(R.id.btnEditProfile);
            btnEditProfile.setOnClickListener(this);
            imageUtils = new ImageUtils();
            return insets;
        });

        // Setup the bottom navigation menu
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_settings); // Mark "Settings" as the current page
        bottomNavigationView.setOnNavigationItemSelectedListener(this::handleNavigationSelection);
    }

    // Handles moving to other screens from the bottom menu
    private boolean handleNavigationSelection(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.nav_home) {
            startActivity(new Intent(getApplicationContext(), HomePage.class));
            finish();
            overridePendingTransition(0, 0);
            return true;
        } else if (itemId == R.id.nav_settings) {
            return true; // Already here
        } else if (itemId == R.id.nav_aichef) {
            startActivity(new Intent(getApplicationContext(), AiPage.class));
            finish();
            overridePendingTransition(0, 0);
            return true;
        } else if (itemId == R.id.nav_profile) {
            startActivity(new Intent(getApplicationContext(), Profile.class));
            finish();
            overridePendingTransition(0, 0);
            return true;
        }
        return false;
    }

    @Override
    public void onClick(View view) {
        if (view == btnEditProfile) {
            showEditProfileDialog();//Function for edit profile
        }

        // If the Log Out button is clicked
        if(view == LogOutSettings){
            // 1. Log out from Firebase
            authRepository.logout();

            // 2. Tell the local memory that we are no longer logged in
            SharedPreferences.Editor editor = sp.edit();
            editor.putBoolean(IS_LOGGED_IN, false);
            editor.apply();

            //cancel the alarm
            com.example.finalproject.utils.AlarmHelper.cancelDaily(Settings.this);

            // 3. Go back to the Login screen (MainActivity)
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
            Toast.makeText(Settings.this, "Log Out Success", Toast.LENGTH_SHORT).show();
        }

        // If the About button is clicked, show the info page
        if(view == aboutSettings){
            Intent intent = new Intent(this, Info.class);
            startActivity(intent);
        }

        // If the Create Recipe button is clicked, open that page
        if(view == createRecipe){
            Intent intent = new Intent(Settings.this, CreateRecipe.class);
            startActivity(intent);
        }
    }

    // This runs when the user flips the Switch (Music on/off)
    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
        Intent serviceIntent = new Intent(this, MusicService.class);
        if(isChecked){
            // If the switch is ON, start the music service
            startService(serviceIntent);
        } else {
            // If the switch is OFF, stop the music service
            stopService(serviceIntent);
        }
    }


    //Edit profile
    private void showEditProfileDialog() {
        String uid = authRepository.getCurrentUser().getUid();

        // user data
        authRepository.getUserData(uid, new AuthRepository.UserDataCallback() {
            @Override
            public void onUserReceived(Users user) {
                Dialog dialog = new Dialog(Settings.this);
                dialog.setContentView(R.layout.register); // שימוש ב-Layout הקיים של ההרשמה
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

                // dialog connection
                EditText etName = dialog.findViewById(R.id.FullNameRegister);
                EditText etEmail = dialog.findViewById(R.id.emailRegister);
                EditText etPass = dialog.findViewById(R.id.passwordRegister);
                EditText etBirth = dialog.findViewById(R.id.BirthDateRegister);
                EditText etPhone = dialog.findViewById(R.id.PhoneNumberRegister);
                dialogImageButton = dialog.findViewById(R.id.imageButtonProfile);
                Button btnSave = dialog.findViewById(R.id.signUpRegister);

                TextView text1 = dialog.findViewById(R.id.text1);
                TextView text2 = dialog.findViewById(R.id.text2);

                text1.setText("Edit Profile");
                text2.setText("Update your profile information");
                btnSave.setText("Save Changes");

                // fill the fields
                etName.setText(user.getFullNameUsers());
                etEmail.setText(user.getEmailUsers());
                etPass.setText(user.getPasswordUsers());
                etBirth.setText(user.getBirthDateUsers());
                etPhone.setText(user.getPhoneNumberUsers());

                if (user.getProfilePicBase64() != null && !user.getProfilePicBase64().isEmpty()) {
                    base64Image = user.getProfilePicBase64();
                    dialogImageButton.setImageBitmap(imageUtils.convert64base(base64Image));
                }

                // block email and password
                etEmail.setEnabled(false);
                etEmail.setAlpha(0.5f);
                etPass.setEnabled(false);
                etPass.setAlpha(0.5f);

                // open gallery/camera
                dialogImageButton.setOnClickListener(v -> showImageSourceDialog());

                btnSave.setOnClickListener(v -> {
                    // create updated profile object
                    Users updatedUser = new Users(
                            etName.getText().toString(),
                            user.getEmailUsers(),
                            user.getPasswordUsers(),
                            etBirth.getText().toString(),
                            etPhone.getText().toString(),
                            base64Image
                    );

                    authRepository.updateUserData(uid, updatedUser, new AuthRepository.AuthCallback() {
                        @Override
                        public void onSuccess(String uid) {
                            Toast.makeText(Settings.this, "Profile Updated!", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        }

                        @Override
                        public void onError(String message) {
                            Toast.makeText(Settings.this, "Update Failed: " + message, Toast.LENGTH_SHORT).show();
                        }
                    });
                });

                dialog.show();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(Settings.this, "Error fetching data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // choose photo logic

    private void showImageSourceDialog() {
        String[] options = {"Camera", "Gallery"};
        new AlertDialog.Builder(this)
                .setTitle("Select Image Source")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) openCamera();
                    else openGallery();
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

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    profileBitmap = (Bitmap) result.getData().getExtras().get("data");
                    Bitmap resized = imageUtils.getResizedBitmap(profileBitmap, 500);
                    dialogImageButton.setImageBitmap(resized);
                    base64Image = imageUtils.convertTo64Base(resized);
                }
            });

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    try {
                        profileBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), result.getData().getData());
                        Bitmap resized = imageUtils.getResizedBitmap(profileBitmap, 500);
                        dialogImageButton.setImageBitmap(resized);
                        base64Image = imageUtils.convertTo64Base(resized);
                    } catch (IOException e) { e.printStackTrace(); }
                }
            });
}