package com.example.exp2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;

import java.util.Random;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    Button b1;
    Button random_num;
    Random rand = new Random();
    TextView randomText;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        // this button takes the user to a separate view
        b1 = findViewById(R.id.next_button);
        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(MainActivity.this, HomeActivity.class);
                startActivity(i);
            }
        });
        // this random number system can possibly be used to generate a strong, random password
        randomText = findViewById(R.id.randomNumberText);
        random_num = findViewById(R.id.random_number);
        random_num.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {randomText.setText(String.valueOf(rand.nextInt(1000)));
            }
        });
    }
}