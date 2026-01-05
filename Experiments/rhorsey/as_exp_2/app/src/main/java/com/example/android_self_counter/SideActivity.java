package com.example.android_self_counter;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SideActivity extends AppCompatActivity {

    private TextView messageText;
    private Button showButton;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_side);

        messageText = findViewById(R.id.number_accounts);
        showButton = findViewById(R.id.show_button);

        /* Extract data passed from MainActivity */
        String counterValue = getIntent().getStringExtra("NUM");
        if (counterValue == null || counterValue.isEmpty()) {
            messageText.setText("0"); // Default to 0 if there's an issue
        } else {
            messageText.setText(counterValue);
        }

        /* Click listener to return to MainActivity */
        showButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int newCounterValue = 0;
                try {
                    newCounterValue = Integer.parseInt(messageText.getText().toString());
                } catch (NumberFormatException e) {
                    newCounterValue = 0; // Fallback to 0 if parsing fails
                }

                Intent intent = new Intent(SideActivity.this, MainActivity.class);
                intent.putExtra("NEW_NUM", newCounterValue);
                startActivity(intent);
            }
        });
    }
}
