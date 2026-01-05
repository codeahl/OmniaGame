package com.example.cards_collection;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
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
import com.android.volley.toolbox.StringRequest;

import java.util.HashMap;
import java.util.Map;

public class DeleteCardsActivity extends AppCompatActivity {

    private final String url = "http://coms-3090-045.class.las.iastate.edu:8080/api/usercards/";

    private EditText editId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_delete_cards);

        editId = findViewById(R.id.editIdDEL);
        Button delCardButton = findViewById(R.id.DELETECardButton);

        delCardButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makeDeleteRequest();
            }
        });
    }

    private void makeDeleteRequest() {
        StringRequest stringRequest = new StringRequest(Request.Method.DELETE, url + editId.getText().toString(),
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Display the first 500 characters of the response string.
                        // String response can be converted to JSONObject via
                        // JSONObject object = new JSONObject(response);
                        Toast.makeText(getApplicationContext(), "deleted usercard " + editId.getText().toString(), Toast.LENGTH_LONG).show();
                        Log.d("Volley Response", url + editId.getText().toString());
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", "Error: " + error.toString());
                        Toast.makeText(getApplicationContext(), "Error: " + error.toString(), Toast.LENGTH_LONG).show();
                    }
                }) {

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return new HashMap<String, String>();
            }

            @Override
            protected Map<String, String> getParams() {
                return new HashMap<String, String>();
            }
        };

        // Adding request to request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(stringRequest);

    }
}