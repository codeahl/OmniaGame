package com.example.user_login;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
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
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class Edit extends AppCompatActivity {

    private TextView editIdNumber;
    private String idNumber;

    private TextView editEmailInput;
    private String email;

    private TextView editUsernameInput;
    private String username;

    private TextView editPasswordInput;
    private String password;
    private static final String URL_JSON_OBJECT = "http://coms-3090-045.class.las.iastate.edu:8080/api/accounts";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit);

        editIdNumber = findViewById(R.id.editidtext);
        editPasswordInput = findViewById(R.id.editpasswordtext);
        editUsernameInput = findViewById(R.id.editusernametext);
        editEmailInput = findViewById(R.id.editemailtext);
        Button btnJsonObjReq = findViewById(R.id.editbutton);

        btnJsonObjReq.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makeJsonObjReq();
            }
        });
    }

    private void makeJsonObjReq() {
        final JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("username", editUsernameInput.getText().toString());
            jsonObject.put("email", editEmailInput.getText().toString());
            jsonObject.put("password", editPasswordInput.getText().toString());
        } catch (JSONException e) {
            // handle exception
        }
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.PUT,
                URL_JSON_OBJECT + "/" + editIdNumber.getText().toString(),
                jsonObject, // Pass null as the request body since it's a GET request
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("Volley Response", response.toString());
                        Toast.makeText(getApplicationContext(), "Edit Successful", Toast.LENGTH_SHORT).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                        Toast.makeText(getApplicationContext(), "Edit Failed", Toast.LENGTH_SHORT).show();
                        Log.e("Json Body", jsonObject.toString());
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