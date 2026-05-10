package com.example.dicegameproject;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Environment;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

import java.io.File;

public class GameSettings {

    public static boolean Difficulty = false; // Default difficulty mode (false for easy, true for hard)
    private static int targetScore = 89; // Default target score

    public static void setDifficulty(Context context, boolean difficulty) {
        // takes the difficulty boolean (false = easy, true = hard) and stores it in shared preferences
        SharedPreferences sharedPreferences = context.getSharedPreferences("gameSettings", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("hardMode", difficulty);
        editor.apply();
    }
    public static boolean getDifficulty (Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("gameSettings", MODE_PRIVATE);
        return sharedPreferences.getBoolean("hardMode", Difficulty);
    }

    public static int getTargetScore(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("gameSettings", MODE_PRIVATE);
        return sharedPreferences.getInt("targetScore", targetScore); // Retrieve or use default
    }

    public static void setTargetScore(Context context, int score) {
        // takes the target score integer and stores it in shared preferences
        SharedPreferences sharedPreferences = context.getSharedPreferences("gameSettings", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("targetScore", score);
        editor.apply();
    }

    public static String getDirectoryPath(Context context) {
        File directory = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (directory != null) {
            String path = directory.getAbsolutePath();
            return path;
        }
        return null;
    }

    // Save image URI to SharedPreferences
    public static void saveImageUri(Context context, String uri) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("gameSettings", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("imageUri", uri);
        editor.apply();
    }

    // Retrieve image URI from SharedPreferences and display it
    public static void loadImageFromPreferences(Context context, ImageView imageView) {
        // Load opponent image
        SharedPreferences sharedPreferences = context.getSharedPreferences("gameSettings", MODE_PRIVATE);
        String imageUri = sharedPreferences.getString("imageUri", null);
        if (imageUri != null) {
            Glide.with(context)
                    .load(imageUri)
                    .centerCrop()
                    .override(200, 200)
                    .into(imageView);
        } else {
            imageView.setImageResource(R.drawable.profile_pic); // Default image
        }
    }
}
