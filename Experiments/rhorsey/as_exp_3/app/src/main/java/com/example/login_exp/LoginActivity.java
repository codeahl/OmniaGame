package com.example.login_exp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        TextView usernameInput = findViewById(R.id.usernameInput);
        TextView passwordInput = findViewById(R.id.passwordInput);
        Button loginButton = findViewById(R.id.loginButton);
        usernameEditText = findViewById(R.id.username_edit_login);  // link to username edtext in the Login activity XML
        passwordEditText = findViewById(R.id.password_edit_login);  // link to password edtext in the Login activity XML

        Bundle extras = getIntent().getExtras();
        String correctUsername = extras.getString("username");
        String correctPassword = extras.getString("password");

        loginButton.setOnClickListener(v -> {
            String enteredUsername = usernameEditText.getText().toString();
            String enteredPassword = passwordEditText.getText().toString();

            if (enteredUsername.equals(correctUsername) && enteredPassword.equals(correctPassword)) {
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.putExtra("username", enteredUsername);
                startActivity(intent);
            } else {
                Toast.makeText(getApplicationContext(), "Password don't match", Toast.LENGTH_LONG).show();
            }
        });
    }
}