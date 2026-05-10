package com.example.dicegameproject;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

public class winScreen extends AppCompatActivity {

    private ImageView oppPic;
    private ImageView winExplode;
    private ImageView winConfetti;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_win_screen);

        Button btnReturn = (Button) findViewById(R.id.winReturnButton);
        btnReturn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(winScreen.this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            }
        });

        oppPic = findViewById(R.id.oppPicWin);
        // Load opponent image
        GameSettings.loadImageFromPreferences(this, oppPic);

        winExplode = findViewById(R.id.winGifExplosion);
        // Load fire animation or image
        Glide.with(this)
                .asGif()
                .load(R.drawable.explosion)
                .into(winExplode);

        winConfetti = findViewById(R.id.confetti);
        // Load fire animation or image
        Glide.with(this)
                .asGif()
                .load(R.drawable.confetti)
                .into(winConfetti);
    }
}