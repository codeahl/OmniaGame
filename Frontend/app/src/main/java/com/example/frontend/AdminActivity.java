package com.example.frontend;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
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

import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

import com.google.android.material.button.MaterialButton;

public class AdminActivity extends AppCompatActivity {

    private static final String URL_JSON_OBJECT = "http://coms-3090-045.class.las.iastate.edu:8080/api/accounts";
    boolean isAdmin;
    private EditText idEditText;
    private TextView msgResponse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        msgResponse = findViewById(R.id.jsonGET);
        idEditText = findViewById(R.id.id_input_edt);
        Button deleteButton = findViewById(R.id.delete_button);
        Button getButton = findViewById(R.id.get_button);
        MaterialButton backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        });

        deleteButton.setOnClickListener(v -> {
            String userID = idEditText.getText().toString().trim();
            if (!userID.isEmpty()) {
                deleteAccount(userID);
            } else {
                Toast.makeText(this, "Please enter an account ID", Toast.LENGTH_SHORT).show();
            }
        });

        getButton.setOnClickListener(v -> {
            String userID = idEditText.getText().toString().trim();
            if (userID.isEmpty()) {
                getAllAccounts();
            } else {
                getSpecificAccount(userID);
            }
        });
    }

    private void getAllAccounts() {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                URL_JSON_OBJECT,
                null,
                response -> {
                    Log.d("Volley Response", response.toString());
                    msgResponse.setText(response.toString());
                    Toast.makeText(getApplicationContext(), "Retrieved all accounts", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Log.e("Volley Error", "Error: " + error.getMessage());
                    Toast.makeText(getApplicationContext(), "Error retrieving accounts", Toast.LENGTH_SHORT).show();
                    msgResponse.setText("Error retrieving accounts");
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void getSpecificAccount(String accountId) {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                URL_JSON_OBJECT + "/" + accountId,
                null,
                response -> {
                    Log.d("Volley Response", response.toString());
                    msgResponse.setText(response.toString());
                    Toast.makeText(getApplicationContext(), "Retrieved account " + accountId, Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Log.e("Volley Error", "Error: " + (error.getMessage() != null ? error.getMessage() : "Unknown error"));
                    Toast.makeText(getApplicationContext(), "Error retrieving account", Toast.LENGTH_SHORT).show();
                    msgResponse.setText("Error retrieving account: Account not found");
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void deleteAccount(String accountId) {
        StringRequest request = new StringRequest(
                Request.Method.DELETE,
                URL_JSON_OBJECT + "/" + accountId,
                response -> {
                    Toast.makeText(getApplicationContext(), "Account " + accountId + " deleted successfully", Toast.LENGTH_SHORT).show();
                    msgResponse.setText("Account " + accountId + " deleted successfully");
                    idEditText.setText("");
                    getAllAccounts();
                },
                error -> {
                    Log.e("Volley Error", "Error: " + (error.getMessage() != null ? error.getMessage() : "Unknown error"));
                    Toast.makeText(getApplicationContext(), "Error deleting account", Toast.LENGTH_SHORT).show();
                    msgResponse.setText("Error deleting account: " + error.getMessage());
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
}