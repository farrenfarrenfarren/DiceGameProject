package com.example.dicegameproject;

import androidx.appcompat.app.AppCompatActivity;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.Random;

public class mainGameScreen extends AppCompatActivity {
    private static int[] diceImages = {
            R.drawable.die_1, R.drawable.die_2, R.drawable.die_3,
            R.drawable.die_4, R.drawable.die_5, R.drawable.die_6
    };

    private ImageView[] playerDiceViews;
    private ImageView[] oppDiceViews;
    private ImageView oppPic;
    private int[] playerDice = new int[5];
    private int[] oppDice = new int[5];
    private boolean[] playerDiceSelected = {false, false, false, false, false};
    private boolean[] oppDiceSelected = {false, false, false, false, false};
    private TextView playerScoreText, oppScoreText, targetScoreText;
    private Random random;
    private int playerScore = 0, oppScore = 0, targetScore, tpScorer = 0, toScorer = 0, rerollCount = 0;
    private Button rerollButton;
    private Button scoreButton;
    private boolean gameDifficulty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_game_screen);

        // initialize views
        playerDiceViews = new ImageView[]{
                findViewById(R.id.dice1),
                findViewById(R.id.dice2),
                findViewById(R.id.dice3),
                findViewById(R.id.dice4),
                findViewById(R.id.dice5)
        };

        oppDiceViews = new ImageView[]{
                findViewById(R.id.oppdice1),
                findViewById(R.id.oppdice2),
                findViewById(R.id.oppdice3),
                findViewById(R.id.oppdice4),
                findViewById(R.id.oppdice5)
        };

        playerScoreText = findViewById(R.id.scoreText);
        oppScoreText = findViewById(R.id.oppScoreText);
        targetScoreText = findViewById(R.id.targetScoreText);
        random = new Random();

        // initialize dice click listeners for player
        for (int i = 0; i < playerDiceViews.length; i++) {
            final int index = i;
            playerDiceViews[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    playerDiceSelected[index] = !playerDiceSelected[index]; // toggle selection
                    playerDiceViews[index].setAlpha(playerDiceSelected[index] ? 0.5f : 1.0f); // Highlight selected dice
                }
            });
        }

        // reroll button for player
        rerollButton = findViewById(R.id.rerollButton);
        rerollButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rollPlayerDice();
                rerollCount++;
                for (int i = 0; i < playerDiceViews.length; i++) {
                    playerDiceSelected[i] = false; // reset selection
                    playerDiceViews[i].setAlpha(1.0f); // reset transparency
                }
                if (rerollCount >= 2) {
                    rerollButton.setEnabled(false); // disable after two uses
                    rerollButton.setAlpha(0.5f); // 50% transparency
                }
            }
        });

        scoreButton = findViewById(R.id.scoreButton);
        scoreButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateScores();
                rollAllDice();
            }
        });

        gameDifficulty = GameSettings.getDifficulty(this);
        targetScore = GameSettings.getTargetScore(this);
        targetScoreText.setText(String.valueOf(targetScore));

        oppPic = findViewById(R.id.oppPic);
        // Load opponent image
        GameSettings.loadImageFromPreferences(this, oppPic);

        // roll all dice at the start
        rollAllDice();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // update the target score text when returning to this screen
        targetScore = GameSettings.getTargetScore(this);
        targetScoreText.setText(String.valueOf(targetScore));
    }

    private void rollAllDice() {
        rollPlayerDice();
        rollOpponentDice();
        rerollOpponentDice();
    }

    private void rollPlayerDice() {
        playerScore = 0; // reset player score for this roll
        for (int i = 0; i < playerDice.length; i++) {
            if (!playerDiceSelected[i]) {
                playerDice[i] = random.nextInt(6) + 1; // roll dice (1-6)
                int newDiceImage = diceImages[playerDice[i] - 1]; // Get new dice image
                animateDiceFlip(playerDiceViews[i], newDiceImage); // Animate dice flip
            }
            playerScore += playerDice[i]; // add to score
        }
    }

    private void rollOpponentDice() {
        oppScore = 0; // reset opponent score for this roll
        for (int i = 0; i < oppDice.length; i++) {
            if (!oppDiceSelected[i]) {
                oppDice[i] = random.nextInt(6) + 1; // roll dice (1-6)
                int newDiceImage = diceImages[oppDice[i] - 1]; // Get new dice image
                animateDiceFlip(oppDiceViews[i], newDiceImage); // Animate dice flip
            }
            oppScore += oppDice[i]; // add to score
        }
    }

    private void rerollOpponentDice() {
        if (!gameDifficulty) {
            // easy mode - reroll random number of dice
            for (int i = 0; i < (int)(Math.random() * (6 - 0)); i++) {
                int index;
                do {
                    index = random.nextInt(5); // select a random die
                } while (oppDiceSelected[index]); // ensure it's not already selected
                oppDice[index] = random.nextInt(6) + 1; // reroll the die
                oppDiceViews[index].setImageResource(diceImages[oppDice[index] - 1]); // update image
            }
        }
        else {
            // hard mode - reroll dice with value 3 or less (aiming for higher numbers)
            // hard mode ai manages to stay within 10 points of the player or pass them when the
            // player uses rerolls and quickly passes the player when continually scoring without
            // rerolling, while easy mode stays usually within 20 points
            for (int i = 0; i < playerDiceViews.length; i++) {
                int index;
                do {
                    index = random.nextInt(5); // select a random die
                } while (oppDiceSelected[index]); // ensure it's not already selected
                if (oppDice[index] <= 3) {
                    oppDice[index] = random.nextInt(6) + 1; // reroll the die
                    oppDiceViews[index].setImageResource(diceImages[oppDice[index] - 1]); // update image
                }
            }
        }
        // recalculate opponent score after reroll
        oppScore = 0;
        for (int die : oppDice) {
            oppScore += die;
        }
    }

    private void animateDiceFlip(ImageView diceView, int newDiceImage) {
        // Rotate to 90 degrees
        ObjectAnimator rotate1 = ObjectAnimator.ofFloat(diceView, "rotationY", 0f, 90f);
        rotate1.setDuration(150);
        rotate1.setInterpolator(new AccelerateDecelerateInterpolator());

        // Rotate back to 0 degrees
        ObjectAnimator rotate2 = ObjectAnimator.ofFloat(diceView, "rotationY", 90f, 180f);
        rotate2.setDuration(150);
        rotate2.setInterpolator(new AccelerateDecelerateInterpolator());

        // Update the dice face at the mid-point
        rotate1.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {}

            @Override
            public void onAnimationEnd(Animator animation) {
                diceView.setImageResource(newDiceImage); // Update dice face
                rotate2.start(); // Start the second half of the animation
            }

            @Override
            public void onAnimationCancel(Animator animation) {}

            @Override
            public void onAnimationRepeat(Animator animation) {}
        });
        rotate1.start(); // Start the first half of the animation
    }

    private void updateScores() {
        // increment total scores
        tpScorer += playerScore;
        toScorer += oppScore;
        // reset reroll count
        rerollCount = 0;
        // update score texts
        playerScoreText.setText("Player Score: " + tpScorer);
        oppScoreText.setText("Opponent Score: " + toScorer);
        // check for win/lose conditions
        if (tpScorer >= targetScore) {
            Intent i = new Intent(mainGameScreen.this, winScreen.class);
            startActivity(i);
            return; // exit the method to prevent further execution
        } else if (toScorer >= targetScore) {
            Intent i = new Intent(mainGameScreen.this, loseScreen.class);
            startActivity(i);
            return; // exit the method to prevent further execution
        }
        // reset game state for the next round
        for (int i = 0; i < playerDiceViews.length; i++) {
            playerDiceViews[i].setEnabled(true);
            playerDiceSelected[i] = false;
            playerDiceViews[i].setAlpha(1.0f);
        }
        rerollButton.setEnabled(true);
        rerollButton.setAlpha(1.0f);
        // reset round scores
        playerScore = 0;
        oppScore = 0;
    }
}