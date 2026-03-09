package com.example.finalproject.models;

public class Users {
    // Member variables to store user information
    private String fullNameUsers;
    private String emailUsers;
    private String passwordUsers;
    private String birthDateUsers;
    private String phoneNumberUsers;
    private String profilePicBase64; // String that holds the profile image data

    // Empty constructor: Firebase needs this to convert database data back into a Java object
    public Users() {
    }

    // Full constructor: Used when creating a new user during registration
    public Users(String fullNameUsers, String emailUsers, String passwordUsers, String birthDateUsers, String phoneNumberUsers, String profilePicBase64) {
        this.fullNameUsers = fullNameUsers;
        this.emailUsers = emailUsers;
        this.passwordUsers = passwordUsers;
        this.birthDateUsers = birthDateUsers;
        this.phoneNumberUsers = phoneNumberUsers;
        this.profilePicBase64 = profilePicBase64; // Initialize the profile picture field
    }

    // --- Getters and Setters ---
    // These methods allow other parts of the app to read (get) or update (set) the user data

    public String getFullNameUsers() {
        return fullNameUsers;
    }

    public void setFullNameUsers(String fullNameUsers) {
        this.fullNameUsers = fullNameUsers;
    }

    public String getEmailUsers() {
        return emailUsers;
    }

    public void setEmailUsers(String emailUsers) {
        this.emailUsers = emailUsers;
    }

    public String getPasswordUsers() {
        return passwordUsers;
    }

    public void setPasswordUsers(String passwordUsers) {
        this.passwordUsers = passwordUsers;
    }

    public String getBirthDateUsers() {
        return birthDateUsers;
    }

    public void setBirthDateUsers(String birthDateUsers) {
        this.birthDateUsers = birthDateUsers;
    }

    public String getPhoneNumberUsers() {
        return phoneNumberUsers;
    }

    public void setPhoneNumberUsers(String phoneNumberUsers) {
        this.phoneNumberUsers = phoneNumberUsers;
    }

    // Returns the profile picture as a Base64 string
    public String getProfilePicBase64() {
        return profilePicBase64;
    }

    public void setProfilePicBase64(String profilePicBase64) {
        this.profilePicBase64 = profilePicBase64;
    }
}