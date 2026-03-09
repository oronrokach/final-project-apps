package com.example.finalproject.data;

import androidx.annotation.NonNull;
import com.example.finalproject.models.Recipes;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;

public class RecipeRepository {
    private static RecipeRepository instance;
    private DatabaseReference recipesRef;

    // Initialize the connection to the "Recipes" node in Firebase
    private RecipeRepository() {
        recipesRef = FirebaseDatabase.getInstance().getReference("Recipes");
    }

    // Singleton: Ensures only one instance of the repository exists
    public static synchronized RecipeRepository getInstance() {
        if (instance == null) instance = new RecipeRepository();
        return instance;
    }

    // Callback for simple actions like saving or deleting
    public interface ActionCallback {
        void onSuccess();
        void onError(String message);
    }

    // Callback for retrieving a list of recipes
    public interface DataCallback {
        void onDataReceived(ArrayList<Recipes> recipes);
        void onError(String message);
    }

    /**
     * Saves a new recipe or updates an existing one.
     * If the recipe name was changed, it deletes the old entry first.
     */
    public void saveRecipe(Recipes recipe, String oldNameIfNeeded, ActionCallback callback) {
        // If editing and the name changed, remove the old record first
        if (oldNameIfNeeded != null && !oldNameIfNeeded.equals(recipe.getNameRecipe())) {
            recipesRef.child(oldNameIfNeeded).removeValue();
        }

        // Save the current recipe data using the name as the key
        recipesRef.child(recipe.getNameRecipe()).setValue(recipe)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // Removes a recipe from the database using its name
    public void deleteRecipe(String recipeName, ActionCallback callback) {
        recipesRef.child(recipeName).removeValue()
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // Retrieves all recipes available in the database
    public void getAllRecipes(DataCallback callback) {
        recipesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ArrayList<Recipes> list = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Recipes r = child.getValue(Recipes.class);
                    if (r != null) list.add(r);
                }
                callback.onDataReceived(list);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    // Filters recipes by a specific category (e.g., "Dessert")
    public void getRecipesByCategory(String category, DataCallback callback) {
        Query query = recipesRef.orderByChild("categoryRecipe").equalTo(category);
        fetchQuery(query, callback);
    }

    // Filters recipes to show only those created by a specific user (for Profile)
    public void getRecipesByUser(String uid, DataCallback callback) {
        Query query = recipesRef.orderByChild("creatorUid").equalTo(uid);
        fetchQuery(query, callback);
    }

    // Private helper function to handle database queries and avoid repeating code
    private void fetchQuery(Query query, DataCallback callback) {
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ArrayList<Recipes> list = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Recipes r = child.getValue(Recipes.class);
                    if (r != null) list.add(r);
                }
                callback.onDataReceived(list);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public interface ImageCallback {
        void onImageRetrieved(String base64Image);
    }

    // Specifically retrieves the image string (Base64) for a single recipe
    public void retrieveRecipeImage(String recipeId, ImageCallback callback) {
        recipesRef.child(recipeId).child("picRecipe").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String base64Image = snapshot.getValue(String.class);
                    callback.onImageRetrieved(base64Image);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Error handling can be added here
            }
        });
    }
}