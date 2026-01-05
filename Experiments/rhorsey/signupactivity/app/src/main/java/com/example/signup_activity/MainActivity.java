package com.example.signup_activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;
import org.w3c.dom.Text;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private final String url = "http://coms-3090-045.class.las.iastate.edu:8080/api/accounts";

    private EditText emailEditText; //defines email edittext variable
    private EditText usernameEditText;  // define username edittext variable
    private EditText passwordEditText;  // define password edittext variable

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        usernameEditText = findViewById(R.id.username_input_edt);  // link to username edtext in the Signup activity XML
        passwordEditText = findViewById(R.id.password_input_edt);  // link to password edtext in the Signup activity XML
        emailEditText = findViewById(R.id.email_input_edt);
        // define signup button variable
        Button signupButton = findViewById(R.id.signup_button);  // link to signup button in the Signup activity XML

        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String signupUsername = usernameEditText.getText().toString();
                String signupPassword = passwordEditText.getText().toString();
                String signupEmail = emailEditText.getText().toString();

                if (signupUsername.isEmpty()){
                    signupUsername = null;
                    Toast.makeText(getApplicationContext(), "ERROR: Username not provided", Toast.LENGTH_LONG).show();
                }
                else if (signupPassword.isEmpty()){
                    signupPassword = null;
                    Toast.makeText(getApplicationContext(), "ERROR: password not provided", Toast.LENGTH_LONG).show();
                }
                else if (signupEmail.isEmpty()){
                    signupEmail = null;
                    Toast.makeText(getApplicationContext(), "ERROR: email not provided", Toast.LENGTH_LONG).show();
                }
                else {
                    postRequest(signupEmail, signupUsername, signupPassword);
                }
            }
        });
    }

    private void postRequest(String email, String user, String pass) {

        // Convert input to JSONObject
        String objString = "{\"username\": \"" + user + "\",\"email\": \"" + email + "\", \"password\": \"" + pass + "\"}";
        JSONObject postBody = null;
        try {
            // etRequest should contain a JSON object string as your POST body
            // similar to what you would have in POSTMAN-body field
            // and the fields should match with the object structure of @RequestBody on sb
            postBody = new JSONObject(objString);
            Log.d("postBody text", postBody.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }

        JSONObject finalPostBody = postBody;
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                postBody,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        assert finalPostBody != null;
                        Toast.makeText(getApplicationContext(), finalPostBody.toString(), Toast.LENGTH_LONG).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                /*
                                headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
                                headers.put("Content-Type", "application/json");
                */
                return new HashMap<>();
            }

            @Override
            protected Map<String, String> getParams() {
                //                params.put("param1", "value1");
                //                params.put("param2", "value2");
                return new HashMap<String, String>();
            }
        };

        // Adding request to request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }
}