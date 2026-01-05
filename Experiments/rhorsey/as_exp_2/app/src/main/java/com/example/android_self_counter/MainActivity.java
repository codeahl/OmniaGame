package com.example.android_self_counter;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Objects;

public class MainActivity extends AppCompatActivity {

    private TextView numberTxt; // define number textview variable
    private Button increaseBtn; // define increase button variable
    private Button decreaseBtn; // define decrease button variable
    private Button hideBtn;     // define back button variable

    private int counter;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        /* INITIALIZE BUTTONS AND TEXT VIEWS */
        numberTxt = findViewById(R.id.number_accounts);
        increaseBtn = findViewById(R.id.inc_button);
        decreaseBtn = findViewById(R.id.dec_button);
        hideBtn = findViewById(R.id.show_button);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            counter = extras.getInt("NEW_NUM", 0); // Default to 0 if missing
        } else {
            counter = 0;
        }
        numberTxt.setText(String.valueOf(counter)); // Update textview on start


        /* when increase btn is pressed, counter++, reset number textview */
        increaseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(++counter));
            }
        });

        /* when decrease btn is pressed, counter--, reset number textview */
        decreaseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                numberTxt.setText(String.valueOf(counter - 1 >= 0 ? --counter : 0));
            }
        });

        /* when back btn is pressed, switch back to MainActivity */
        hideBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SideActivity.class);
                intent.putExtra("NUM", String.valueOf(counter));
                startActivity(intent);
            }
        });

        // Unnecessary
        //
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
    }
}