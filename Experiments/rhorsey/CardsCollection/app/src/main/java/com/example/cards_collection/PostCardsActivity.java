package com.example.cards_collection;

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

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class PostCardsActivity extends AppCompatActivity {

    private EditText editRarity;
    private EditText editHealth;
    private EditText editName;
    private TextView postTextBox;
    private static final String URL_JSON_OBJECT = "http://coms-3090-045.class.las.iastate.edu:8080/api/cards";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_post_cards);

        editRarity = findViewById(R.id.editRarityPOST);
        editHealth = findViewById(R.id.editHealthPOST);
        editName = findViewById(R.id.editNamePOST);
        postTextBox = findViewById(R.id.postTextBox);
        Button postCardButton = findViewById(R.id.PostCardButton);

        postCardButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makePostRequest();
            }
        });
    }

    private void makePostRequest() {
        String objString = "{\"name\": \"" + editName.getText().toString() + "\",\"health\": \"" + editHealth.getText().toString() + "\", \"rarity\": \"" + editRarity.getText().toString() + "\"}";
        JSONObject postBody = null;
        try {
            postBody = new JSONObject(objString);
            Log.d("postBody text", postBody.toString());
        } catch (Exception e) {
            Log.e("JSON Error", e.toString());
        }
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.POST,
                URL_JSON_OBJECT,
                postBody, // Pass null as the request body since it's a GET request
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        postTextBox.setText(response.toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
//                headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
//                headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
//                params.put("param1", "value1");
//                params.put("param2", "value2");
                return params;
            }
        };
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }
}