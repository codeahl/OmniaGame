package com.example.exp3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SignupActivity extends AppCompatActivity {
    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable
    private EditText confirmEditText;   // define confirm edittext variable
    private Button loginButton;         // define login button variable
    private Button signupButton;        // define signup button variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        /* initialize UI elements */
        usernameEditText = findViewById(R.id.username_input_edt);  // link to username edtext in the Signup activity XML
        passwordEditText = findViewById(R.id.password_input_edt);  // link to password edtext in the Signup activity XML
        signupButton = findViewById(R.id.signup_signup_button);  // link to signup button in the Signup activity XML

        /* click listener on login button pressed */
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String signupUsername = usernameEditText.getText().toString();
                String signupPassword = passwordEditText.getText().toString();

                Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                intent.putExtra("username",signupUsername);
                intent.putExtra("password",signupPassword);
                Toast.makeText(getApplicationContext(), "Signing up", Toast.LENGTH_LONG).show();
                startActivity(intent);  // go to LoginActivity
            }
        });

    }
}