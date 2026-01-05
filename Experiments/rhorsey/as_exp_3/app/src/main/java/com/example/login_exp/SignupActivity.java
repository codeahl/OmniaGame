package com.example.login_exp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;



public class SignupActivity extends AppCompatActivity {

    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        TextView usernameInput = findViewById(R.id.usernameInput2);
        TextView passwordInput = findViewById(R.id.passwordInput2);
        Button signUpConfirmButton = findViewById(R.id.signUpConfirmButton);
        usernameEditText = findViewById(R.id.username_edit);  // link to username edtext in the Signup activity XML
        passwordEditText = findViewById(R.id.password_edit);  // link to password edtext in the Signup activity XML

        signUpConfirmButton.setOnClickListener(v -> {
            String username = usernameEditText.getText().toString();
            String password = passwordEditText.getText().toString();

            Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
            intent.putExtra("username", username);
            intent.putExtra("password", password);
            startActivity(intent);
        });
    }
}
