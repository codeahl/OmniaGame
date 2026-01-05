package com.example.user_login_test;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.user_login_test.DashboardActivity;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class MainActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;
    private Button btnLogin;
    private TextView tvDebug;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvDebug = findViewById(R.id.tvDebug);

        // Initialize Volley RequestQueue
        requestQueue = Volley.newRequestQueue(this);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Retrieve user input
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter both email and password", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    // Construct the URL with URL-encoded query parameters (update with your server's URL)
                    String url = "http://coms-3090-045.class.las.iastate.edu:8080/api/accounts"
                            + URLEncoder.encode(email, "UTF-8")
                            + "&password=" + URLEncoder.encode(password, "UTF-8");

                    // Create a GET request using Volley
                    StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                            new Response.Listener<String>() {
                                @Override
                                public void onResponse(String response) {
                                    // Display the server's response in the debug TextView
                                    tvDebug.setText("Response: " + response);

                                    // Check the response (assuming "success" indicates valid credentials)
                                    if ("success".equalsIgnoreCase(response.trim())) {
                                        // Redirect to another screen, e.g., DashboardActivity
                                        Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                                        startActivity(intent);
                                        finish(); // Optionally finish the login activity
                                    } else {
                                        Toast.makeText(MainActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            },
                            new Response.ErrorListener() {
                                @Override
                                public void onErrorResponse(VolleyError error) {
                                    // Display error details in the debug TextView
                                    tvDebug.setText("Error: " + error.getMessage());
                                    Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });

                    // Add the request to the Volley RequestQueue to execute it
                    requestQueue.add(stringRequest);

                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                    tvDebug.setText("Encoding error: " + e.getMessage());
                }
            }
        });
    }
}
