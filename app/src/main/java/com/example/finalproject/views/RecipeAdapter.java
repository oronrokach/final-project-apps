package com.example.finalproject.views;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton; // <--- הוספנו
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.finalproject.controllers.EditRecipe;
import com.example.finalproject.R;
import com.example.finalproject.controllers.RecipePage;

import java.util.ArrayList;

import com.example.finalproject.models.Recipes;
import com.example.finalproject.utils.ImageUtils;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    Context context;
    ArrayList<Recipes> list;
    ImageUtils imageUtils;

    // This variable tells us if we should show the Edit button (e.g., in Profile page)
    boolean isEditable = false;

    // Standard constructor: Used in Search or Category screens (No Edit button)
    public RecipeAdapter(Context context, ArrayList<Recipes> list) {
        this.context = context;
        this.list = list;
        this.imageUtils = new ImageUtils();
        this.isEditable = false; // Default: users cannot edit recipes here
    }

    // Special constructor: Used in Profile page (Enables the Edit button)
    public RecipeAdapter(Context context, ArrayList<Recipes> list, boolean isEditable) {
        this.context = context;
        this.list = list;
        this.imageUtils = new ImageUtils();
        this.isEditable = isEditable;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Create the view for a single recipe item
        View v = LayoutInflater.from(context).inflate(R.layout.recipe_item, parent, false);
        return new RecipeViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipes recipe = list.get(position);

        // Fill the text fields with recipe data
        holder.tvName.setText(recipe.getNameRecipe());
        holder.tvTime.setText(recipe.getTimeRecipe());
        holder.tvDifficulty.setText(recipe.getDifficultyRecipe());
        holder.tvAmount.setText(recipe.getAmountRecipe());

        // Handle the recipe image
        if (recipe.getPicRecipe() != null && !recipe.getPicRecipe().isEmpty()) {
            Bitmap bitmap = imageUtils.convert64base(recipe.getPicRecipe());
            holder.ivImage.setImageBitmap(bitmap);
        }

        // --- Logic for the Edit Button ---
        if (isEditable) {
            holder.btnEdit.setVisibility(View.VISIBLE); // Show the button
            holder.btnEdit.setOnClickListener(v -> {
                // Open the Edit screen and send the recipe data
                Intent intent = new Intent(context, EditRecipe.class);
                intent.putExtra("recipe_data", recipe);
                context.startActivity(intent);
            });
        } else {
            holder.btnEdit.setVisibility(View.GONE); // Hide the button
        }
        // ----------------------------------

        // Clicking the whole card opens the full Recipe Page
        holder.itemView.setOnClickListener(v -> {
            RecipePage.selectedRecipe = recipe;
            Intent intent = new Intent(context, RecipePage.class);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // Function to refresh the list (used for Search bars)
    public void filterList(ArrayList<Recipes> newList) {
        this.list = newList;
        notifyDataSetChanged(); // Tells the list to update the screen
    }

    /**
     * ViewHolder: Holds the UI elements for one single item in the list
     */
    public static class RecipeViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvTime, tvDifficulty, tvAmount;
        ImageView ivImage;
        ImageButton btnEdit; // The edit button variable

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvRecipeName);
            tvTime = itemView.findViewById(R.id.tvRecipeTime);
            tvDifficulty = itemView.findViewById(R.id.tvRecipeDifficulty);
            tvAmount = itemView.findViewById(R.id.tvRecipeAmount);
            ivImage = itemView.findViewById(R.id.ivRecipeImage);
            btnEdit = itemView.findViewById(R.id.btnEditRecipe); // Link to XML
        }
    }
}