package com.example.dicegameproject;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

public class loseScreen extends AppCompatActivity {

    private ImageView oppPic;
    private ImageView loseFire;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lose_screen);

        Button btnReturn = (Button) findViewById(R.id.loseReturnButton);
        btnReturn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(loseScreen.this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            }
        });

        oppPic = findViewById(R.id.oppPicLose);
        // Load opponent image
        GameSettings.loadImageFromPreferences(this, oppPic);

        loseFire = findViewById(R.id.loseFire);
        // Load fire animation or image
        Glide.with(this)
                .asGif()
                .load(R.drawable.lose_fire)
                .into(loseFire);
    }
}