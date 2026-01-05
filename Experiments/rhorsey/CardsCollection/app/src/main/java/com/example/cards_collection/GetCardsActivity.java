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

public class GetCardsActivity extends AppCompatActivity {

    private EditText editIdNumber;
    private String idNumber;
    private TextView getTextBox;
    private static final String URL_JSON_ARRAY = "http://coms-3090-045.class.las.iastate.edu:8080/api/cards";
    private static final String URL_JSON_OBJECT = "http://coms-3090-045.class.las.iastate.edu:8080/api/cards/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_get_cards);

        editIdNumber = findViewById(R.id.EditIdGet);
        getTextBox = findViewById(R.id.getTextBox);
        Button getCardsButton = findViewById(R.id.GetCardsButton);

        getCardsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makeGetRequest();
            }
        });
    }

    private void makeGetRequest() {
        if (editIdNumber.getText().toString().trim().length() == 0) {
            JsonArrayRequest jsonArrReq = new JsonArrayRequest(
                    Request.Method.GET,
                    URL_JSON_ARRAY,
                    null, // Pass null as the request body since it's a GET request
                    new Response.Listener<JSONArray>() {
                        @Override
                        public void onResponse(JSONArray response) {
                            Log.d("Volley Response", response.toString());
                            getTextBox.setText(response.toString());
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
            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonArrReq);

        } else {
            JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                    Request.Method.GET,
                    URL_JSON_OBJECT + editIdNumber.getText().toString(),
                    null, // Pass null as the request body since it's a GET request
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            Log.d("Volley Response", response.toString());
                            getTextBox.setText(response.toString());
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e("Volley Error", error.toString());
                            Toast.makeText(getApplicationContext(), "Id Not Found", Toast.LENGTH_SHORT).show();
                            Log.e("id Number", "<" + editIdNumber.getText().toString() + ">");
                        }
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    HashMap<String, String> headers = new HashMap<String, String>();
                    //                headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
                    //                headers.put("Content-Type", "application/json");
                    return headers;
                }

                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<String, String>();
                    //                params.put("param1", "value1");
                    //                params.put("param2", "value2");
                    return params;
                }
            };
            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);

        }
    }
}