package com.example.finalproject.data;

import androidx.annotation.NonNull;
import com.example.finalproject.models.Users;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AuthRepository {
    private static AuthRepository instance;
    private FirebaseAuth myAuth;
    private DatabaseReference usersRef;

    // This runs once when the tool is created
    private AuthRepository() {
        myAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");
    }

    // Singleton: Ensures we only have one copy of this tool in the whole app
    public static synchronized AuthRepository getInstance() {
        if (instance == null) instance = new AuthRepository();
        return instance;
    }

    // Interface to send results back to the screen (Success or Error)
    public interface AuthCallback {
        void onSuccess(String uid);
        void onError(String message);
    }

    // Interface specifically for getting User data (Name, Image)
    public interface UserDataCallback {
        void onUserReceived(Users user);
        void onError(String message);
    }

    // Login function: Uses email and password to enter the app
    public void login(String email, String password, AuthCallback callback) {
        myAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess(result.getUser().getUid()))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // Register function: Creates a new user account
    public void register(String email, String password, Users userDetails, AuthCallback callback) {
        // 1. Create the user in Firebase Auth
        myAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();

                    // 2. Save the extra details (Full Name, Phone, etc.) in the Database
                    usersRef.child(uid).setValue(userDetails)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(uid))
                            .addOnFailureListener(e -> callback.onError("Account created, but database failed: " + e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // Logout function: Signs the user out of the app
    public void logout() {
        myAuth.signOut();
    }

    // Returns the current logged-in user info (if they exist)
    public FirebaseUser getCurrentUser() {
        return myAuth.getCurrentUser();
    }

    // Gets the full profile data of a user (Name, Picture, etc.) using their UID
    public void getUserData(String uid, UserDataCallback callback) {
        usersRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Get the user object from the database snapshot
                Users user = snapshot.getValue(Users.class);
                if (user != null) callback.onUserReceived(user);
                else callback.onError("User data not found in database");
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public void updateUserData(String uid, Users user, AuthCallback callback) {
        usersRef.child(uid).setValue(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess(uid))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }
}