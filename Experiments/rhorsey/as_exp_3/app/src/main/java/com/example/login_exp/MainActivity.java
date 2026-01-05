package com.example.login_exp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends androidx.appcompat.app.AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView welcomeText = findViewById(R.id.welcomeText);
        Button signupButton = findViewById(R.id.signupButton);

        // Check if username is passed from login
        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("username")) {
            String username = extras.getString("username");
            welcomeText.setText("Welcome " + username);
            signupButton.setVisibility(View.GONE); // Hide sign-up button when logged in
        } else {
            welcomeText.setText("Please sign up");
            signupButton.setVisibility(View.VISIBLE);
        }

        signupButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SignupActivity.class);
            startActivity(intent);
        });
    }
}
