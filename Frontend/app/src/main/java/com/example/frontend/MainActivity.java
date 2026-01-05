package com.example.frontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * this class serves as the login funcitonality for the game.
 * it uses GET requests to compare the database to the users input
 */
public class MainActivity extends AppCompatActivity {
    /**
     * the users input for their username
     */
    EditText usernameInput;
    /**
     * the users password input
     */
    EditText passwordInput;
    /**
     * button that handles the login information
     */
    Button loginButton;
    /**
     * this button changes the intent to the signup view
     */
    private Button signupButton;
    /**
     * sends user to forgot password view
     */
    private TextView forgotPasswordText;
    /**
     * accounts endpoint
     */
    //private static final String URL_JSON_OBJECT = "http://coms-3090-045.class.las.iastate.edu:8080/api/accounts";
    private static final String URL_JSON_OBJECT = "http://10.90.72.138:8080/api/accounts";

    /**
     * initializes page setup for buttons and edittexts
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        // Initialize views
        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        signupButton = findViewById(R.id.signupButton);
        forgotPasswordText = findViewById(R.id.forgotPasswordText);

        // Set up click listeners
        loginButton.setOnClickListener(v -> handleLogin());
        signupButton.setOnClickListener(v -> navigateToSignup());
        forgotPasswordText.setOnClickListener(v -> navigateToForgotPassword());

        // Set up window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /**
     * calls makeLoginRequest when login button is clicked
     */
    private void handleLogin() {
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        makeLoginRequest(username, password);
    }

    /**
     * makes http volley request to compare the usernames in the database to the inputted username
     * if they match, change intent to HomeActivity
     *
     * @param username the typed username from the user
     * @param password the typed password from the user
     */
    private void makeLoginRequest(String username, String password) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET,
                URL_JSON_OBJECT + "/username/" + username,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        try {
                            if (response.getString("password").equals(password)) {
                                Toast.makeText(getApplicationContext(), "Login Successful", Toast.LENGTH_SHORT).show();
                                handleLoginSuccess(response);
                            } else {
                                Toast.makeText(getApplicationContext(), "Incorrect Password", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            Log.e("JSON Error", "Error parsing JSON response", e);
                            Toast.makeText(getApplicationContext(), "Error processing response", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                        Toast.makeText(getApplicationContext(), "Username Not Found", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }

    /**
     * if login is successful change intent to HomeActivity
     * @param response
     */
    private void handleLoginSuccess(JSONObject response) {
        try {
            // Extract user data from response
            String username = response.getString("username");
            int userId = response.getInt("id");  // Get the user ID as an integer
            
            // Start HomeActivity with user data
            Intent intent = new Intent(this, HomeActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
            finish();  // Close MainActivity
            
        } catch (JSONException e) {
            Toast.makeText(this, "Error parsing login response: " + e.getMessage(), 
                         Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * handles intent change to SignupActivity
     */
    private void navigateToSignup() {
        Intent intent = new Intent(this, SignupActivity.class);
        startActivity(intent);
    }

    /**
     * handles intent change to forgotpasswordactivity
     */
    private void navigateToForgotPassword() {
        Intent intent = new Intent(this, ForgotPasswordActivity.class);
        startActivity(intent);
    }
}