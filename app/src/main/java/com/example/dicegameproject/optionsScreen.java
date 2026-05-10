package com.example.dicegameproject;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;

import java.io.IOException;

public class optionsScreen extends AppCompatActivity {

    private EditText targetScoreSetting;
    private int targetScore = 100;
    private Button imageSelectButton;
    private ImageView imageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_options_screen);

        imageView = findViewById(R.id.imageView);
        GameSettings.loadImageFromPreferences(this, imageView);
        imageSelectButton = findViewById(R.id.imageSelectButton);
        Switch difficultySwitch = findViewById(R.id.hardSwitch);
        difficultySwitch.setChecked(GameSettings.getDifficulty(this));
        difficultySwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    // Set to Hard mode
                    GameSettings.setDifficulty(optionsScreen.this, true);
                } else {
                    // Set to Easy mode
                    GameSettings.setDifficulty(optionsScreen.this, false);
                }
            }
        });

        targetScoreSetting = findViewById(R.id.targetScoreSetting);
        targetScoreSetting.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                // Hide the keyboard
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(targetScoreSetting.getWindowToken(), 0);
                }
                return true;
            }
            return false;
        });

        // handle the Choose Image button to trigger
        // the image chooser function
        imageSelectButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        imageChooser();
                    }
                });
    }

    private void imageChooser() {
        Intent i = new Intent();
        i.setType("image/*");
        i.setAction(Intent.ACTION_GET_CONTENT);

        launchSelectImage.launch(i);
    }

    ActivityResultLauncher<Intent> launchSelectImage = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    // do your operation from here....
                    if (data != null && data.getData() != null) {
                        Uri selectedImageUri = data.getData();
                        GameSettings.saveImageUri(optionsScreen.this, selectedImageUri.toString());
                        GameSettings.loadImageFromPreferences(optionsScreen.this, imageView);
                    }
                }
            });

    @Override
    protected void onPause() {
        super.onPause();
        String input = targetScoreSetting.getText().toString();
        try {
            if (!input.trim().isEmpty()) {
                int newTargetScore = Integer.parseInt(input.trim());
                if (newTargetScore > 0) {
                    GameSettings.setTargetScore(this, newTargetScore); // Save the target score
                    // input validation
                } else {
                    targetScoreSetting.setError("Please enter a positive number");
                }
            } else {
                targetScoreSetting.setError("Please enter a number");
            }
        } catch (NumberFormatException e) {
            targetScoreSetting.setError("Invalid number");
        }
    }

}