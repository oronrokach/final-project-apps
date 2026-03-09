package com.example.finalproject.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import java.io.ByteArrayOutputStream;

public class ImageUtils {

    /**
     * Converts a Bitmap image into a Base64 String.
     * This is useful for saving images in Firebase as text.
     */
    public String convertTo64Base(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        // Compress the image to JPEG format to reduce size
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
        byte[] data = byteArrayOutputStream.toByteArray();
        // Convert the byte array into a Base64 string
        return Base64.encodeToString(data, Base64.DEFAULT);
    }

    /**
     * Converts a Base64 String back into a Bitmap image.
     * This is used to show images that were saved in the database.
     */
    public Bitmap convert64base(String base64Code) {
        // Decode the string back into bytes
        byte[] decodedString = Base64.decode(base64Code, Base64.DEFAULT);
        // Turn the bytes back into a Bitmap image
        return BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
    }

    /**
     * Resizes a Bitmap to a smaller size.
     * This prevents the app from crashing and keeps the database light.
     */
    public Bitmap getResizedBitmap(Bitmap image, int maxSize) {
        int width = image.getWidth();
        int height = image.getHeight();

        float bitmapRatio = (float) width / (float) height;
        if (bitmapRatio > 1) {
            // Landscape image
            width = maxSize;
            height = (int) (width / bitmapRatio);
        } else {
            // Portrait or square image
            height = maxSize;
            width = (int) (height * bitmapRatio);
        }
        // Return the new, smaller image
        return Bitmap.createScaledBitmap(image, width, height, true);
    }
}
