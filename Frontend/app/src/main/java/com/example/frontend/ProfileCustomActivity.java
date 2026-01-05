package com.example.frontend;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileCustomActivity extends AppCompatActivity {

    private static String URL_JSON_OBJECT;
    private String newUsername;
    private String newPassword;
    private TextView usernameAndId;
    private TextView msgResponse;
    private String username;
    private String userEmail;
    private String password;
    private int userId;
    private Button adminButton;
    String profUserAndId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_custom);

        usernameAndId = findViewById(R.id.id_input_edt);

        userId = getIntent().getIntExtra("USER_ID", -1);
        URL_JSON_OBJECT = "http://coms-3090-045.class.las.iastate.edu:8080/api/accounts/" + userId;
        setUserEmailAndPass(userId);
        username = getIntent().getStringExtra("USERNAME");
        msgResponse = findViewById(R.id.jsonGET);
        usernameAndId.setText(username + " #" + userId);
        Button deleteButton = findViewById(R.id.delete_button);
        Button getButton = findViewById(R.id.get_button);
        Button editPasswordButton = findViewById(R.id.edit_password);
        Button generateCardButton = findViewById(R.id.generateCard);
        MaterialButton backButton = findViewById(R.id.backButton);
        adminButton = findViewById(R.id.adminButton);
        adminButton.setVisibility(View.GONE);
        loadCards();
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileCustomActivity.this, HomeActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
            finish();
        });

        deleteButton.setOnClickListener(v -> {
            String userID = usernameAndId.getText().toString().trim();
            if (!userID.isEmpty()) {
                deleteAccount(userID);
            } else {
                Toast.makeText(this, "Please enter an account ID", Toast.LENGTH_SHORT).show();
            }
        });
        editPasswordButton.setOnClickListener(v -> {
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_password, null);

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            AlertDialog dialog = builder.setView(dialogView).create();

            // Make dialog background semi-transparent
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.getWindow().setDimAmount(0.8f);
            }

            // Get dialog views
            TextInputEditText passwordInput = dialogView.findViewById(R.id.passwordInput);
            MaterialButton cancelButton = dialogView.findViewById(R.id.cancelButton);
            MaterialButton openChatButton = dialogView.findViewById(R.id.openChatButton);
            dialog.show();

            // Set up button clicks
            cancelButton.setOnClickListener(b -> dialog.dismiss());

            openChatButton.setOnClickListener(c -> {
                newPassword = passwordInput.getText().toString().trim();
                if (newPassword.isEmpty()) {
                    passwordInput.setError("Please enter a valid password");
                    newPassword = password;
                    return;
                }
                password = newPassword;
                putRequest(userEmail, username, password);

            });

        });
        getButton.setOnClickListener(v -> {
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_username, null);

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            AlertDialog dialog = builder.setView(dialogView).create();

            // Make dialog background semi-transparent
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.getWindow().setDimAmount(0.8f);
            }

            // Get dialog views
            TextInputEditText usernameInput = dialogView.findViewById(R.id.usernameInput);
            MaterialButton cancelButton = dialogView.findViewById(R.id.cancelButton);
            MaterialButton openChatButton = dialogView.findViewById(R.id.openChatButton);
            dialog.show();

            // Set up button clicks
            cancelButton.setOnClickListener(b -> dialog.dismiss());

            openChatButton.setOnClickListener(c -> {
                newUsername = usernameInput.getText().toString().trim();
                if (newUsername.isEmpty()) {
                    usernameInput.setError("Please enter a valid username");
                    newUsername = username; //if the username is blank, set it back to original username
                    return;
                }
                username = newUsername;
                putRequest(userEmail, username, password);
                usernameAndId.setText(newUsername + " #" + userId);

            });

        });
        generateCardButton.setOnClickListener(v -> {
            loadCards();
        });
        adminButton.setOnClickListener(v -> navigateToAdmin());
    }


    private void deleteAccount(String accountId) {
        StringRequest request = new StringRequest(Request.Method.DELETE, URL_JSON_OBJECT, response -> {
            Toast.makeText(getApplicationContext(), "Account " + accountId + " deleted successfully", Toast.LENGTH_SHORT).show();
            msgResponse.setText("Account " + accountId + " deleted successfully");
            usernameAndId.setText("");
        }, error -> {
            Log.e("Volley Error", "Error: " + (error.getMessage() != null ? error.getMessage() : "Unknown error"));
            Toast.makeText(getApplicationContext(), "Error deleting account", Toast.LENGTH_SHORT).show();
            msgResponse.setText("Error deleting account: " + error.getMessage());
        });

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void putRequest(String email, String user, String pass) {
        // Construct JSON body
        JSONObject postBody = new JSONObject();
        try {
            postBody.put("username", user);
            postBody.put("email", email);
            postBody.put("password", pass);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error creating request body", Toast.LENGTH_SHORT).show();
            return;
        }

        // Construct full URL with user ID
        String urlWithId = URL_JSON_OBJECT;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, urlWithId, postBody, response -> {
            Toast.makeText(getApplicationContext(), "Details updated successfully!", Toast.LENGTH_SHORT).show();
            Log.d("PUT Response", response.toString());
        }, error -> {
            String errorMessage = error.getMessage() != null ? error.getMessage() : "Error updating details";
            Toast.makeText(getApplicationContext(), errorMessage, Toast.LENGTH_LONG).show();
            Log.e("PUT Error", errorMessage);
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void setUserEmailAndPass(int userId) {
        String url = URL_JSON_OBJECT;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        username = response.getString("username");
                        userEmail = response.getString("email");
                        password = response.getString("password");

                        boolean isAdmin = response.getBoolean("admin");
                        if (isAdmin) {
                            adminButton.setVisibility(View.VISIBLE);
                            adminButton.setOnClickListener(v -> {
                                // Navigate to your admin activity
                                Intent intent = new Intent(ProfileCustomActivity.this, AdminActivity.class);
                                startActivity(intent);
                            });
                        }

                    } catch (Exception e) {
                        Toast.makeText(this, "Error parsing user data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(this, "Error loading user data", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void loadCards() {
        String url = "http://coms-3090-045.class.las.iastate.edu:8080/api/usercards/account/" + userId;

        msgResponse = findViewById(R.id.jsonGET); // Reference to your TextView

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, response -> {
            try {
                if (response.length() > 0) {
                    int randomIndex = (int) (Math.random() * response.length());

                    JSONObject wrapperObj = response.getJSONObject(randomIndex);
                    JSONObject cardObj = wrapperObj.getJSONObject("card");

                    int id = cardObj.getInt("id");
                    String name = cardObj.getString("name");
                    int health = cardObj.getInt("health");
                    String rarity = cardObj.getString("rarity");
                    int dex = cardObj.getInt("dex");

                    // Create a display string
                    String displayText = "Name: " + name + "\nHealth: " + health + "\nRarity: " + rarity + "\nDexterity: " + dex;

                    // Set text to TextView
                    msgResponse.setText(displayText);
                } else {
                    msgResponse.setText("No cards found.");
                }
            } catch (JSONException e) {
                msgResponse.setText("Error parsing card.");
                Log.e("Card Parse Error", e.getMessage());
            }
        }, error -> {
            msgResponse.setText("Error loading cards.");
            Log.e("Card Load Error", error.getMessage());
        });

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void navigateToAdmin() {
        Intent intent = new Intent(this, AdminActivity.class);
        startActivity(intent);
    }

}