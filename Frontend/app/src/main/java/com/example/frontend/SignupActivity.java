package com.example.frontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * This activity handles the create account functionality. It uses 4 edittext modules to get user
 * input for account information, such as username, email, and password, as well as a confirm password module
 * It uses GET requests to make sure there are no duplicate usernames in the database.
 */
public class SignupActivity extends AppCompatActivity {
    /** The module where the user inputs a desired username */
    private EditText usernameInput;
    /** The module where the user inputs a desired email address */
    private EditText emailInput;
    /** The module where the user inputs a desired password */
    private EditText passwordInput;
    /** The module where the user inputs the same password as the passwordInput module */
    private EditText confirmPasswordInput;
    /** button that makes a POST request to create the account in the database */
    private Button createAccountButton;
    /** button that changes the intent to the login activity */
    private Button backToLoginButton;
    /** url that is the endpoint for making any CRUD requests for the account table */
    private static final String URL_JSON_OBJECT = "http://coms-3090-045.class.las.iastate.edu:8080/api/accounts";

    /**
     * initializes the view and sets up the screen for the user to input information.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);

        // Initialize views
        usernameInput = findViewById(R.id.usernameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        createAccountButton = findViewById(R.id.createAccountButton);
        backToLoginButton = findViewById(R.id.backToLoginButton);

        // Set up click listeners
        createAccountButton.setOnClickListener(v -> handleSignup());
        backToLoginButton.setOnClickListener(v -> navigateToLogin());

        // Set up window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /**
     * when create account button is pushed, this method calls the postRequest method, and ensures that each parameter meets its requirements.
     */
    private void handleSignup() {
        String username = usernameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();

        // Basic validation
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        // Add password strength validation
        if (password.length() < 8) {
            Toast.makeText(this, "Password must be at least 8 characters long", Toast.LENGTH_SHORT).show();
            return;
        }

        // Send POST request to the backend to add the account
        postRequest(email, username, password);
    }

    /**
     * changes intent to the login view
     */
    private void navigateToLogin() {
        Intent intent = new Intent(this, MainActivity.class);
        // Clear the activity stack so users can't go back to the signup screen
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    /**
     * uses JSONobject requests to create account in the database with the endpoint /accounts
     * @param email
     * @param user
     * @param pass
     */
    private void postRequest(String email, String user, String pass) {
        // Convert input to JSONObject
        String objString = "{\"username\": \"" + user + "\",\"email\": \"" + email + "\", \"password\": \"" + pass + "\"}";
        JSONObject postBody = null;
        try {
            postBody = new JSONObject(objString);
            Log.d("postBody text", postBody.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }

        JSONObject finalPostBody = postBody;
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                URL_JSON_OBJECT,
                postBody,
                response -> {
                    Toast.makeText(getApplicationContext(), "Account created successfully!", Toast.LENGTH_SHORT).show();
                    navigateToLogin();
                },
                error -> {
                    String errorMessage = error.getMessage() != null ? error.getMessage() : "Error creating account";
                    Toast.makeText(getApplicationContext(), errorMessage, Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        // Adding request to request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
}