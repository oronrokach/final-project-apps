package com.example.finalproject.utils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class FoodAllowlist {

    private static final Set<String> foodSet = new HashSet<>();

    static {
        // פירות וירקות
        foodSet.addAll(Arrays.asList(
                "Banana", "Apple", "Grape", "Orange", "Strawberry", "Pineapple", "Watermelon",
                "Lemon", "Peach", "Pear", "Cherry", "Mango", "Plum", "Apricot", "Avocado",
                "Tomato", "Cucumber", "Carrot", "Potato", "Broccoli", "Spinach", "Corn",
                "Onion", "Garlic", "Pepper", "Bell pepper", "Cabbage", "Lettuce", "Mushroom",
                "Zucchini", "Eggplant", "Pumpkin", "Radish", "Celery", "Asparagus", "Cauliflower"
        ));

        // מוצרי חלב וביצים
        foodSet.addAll(Arrays.asList(
                "Egg", "Cheese", "Milk", "Butter", "Yogurt", "Cream", "Ice cream"
        ));

        // מאפים ופחמימות
        foodSet.addAll(Arrays.asList(
                "Bread", "Toast", "Baguette", "Croissant", "Bun", "Doughnut", "Bagel", "Pancake",
                "Waffle", "Pasta", "Spaghetti", "Pizza", "Rice", "Noodle", "Cookie", "Cake", "Pie"
        ));

        // בשר ודגים
        foodSet.addAll(Arrays.asList(
                "Chicken", "Beef", "Steak", "Pork", "Ham", "Bacon", "Sausage", "Fish", "Seafood",
                "Shrimp", "Sushi", "Salmon", "Tuna", "Burger", "Hamburger", "Hot dog", "Meat"
        ));

        // משקאות וכללי
        foodSet.addAll(Arrays.asList(
                "Coffee", "Tea", "Juice", "Wine", "Beer", "Soda", "Chocolate", "Soup", "Salad",
                "Sandwich", "Sauce", "Sugar", "Flour", "Salt", "Oil"
        ));
    }

    // פונקציה לבדיקה האם מילה היא אוכל
    public static boolean isFood(String label) {
        for (String food : foodSet) {
            if (food.equalsIgnoreCase(label)) {
                return true;
            }
        }
        return false;
    }
}