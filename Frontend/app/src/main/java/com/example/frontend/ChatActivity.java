package com.example.frontend;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;

import java.net.URI;

public class ChatActivity extends AppCompatActivity {

    private EditText messageInput;
    private Button sendButton;
    private Button prevButton;
    private TextView chatView;

    private ChatWebSocketClient webSocketClient;
    private String myUsername;
    private int userId;
    private int friendId;
    private final String TAG = "ChatActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);
        prevButton = findViewById(R.id.backButton);
        chatView = findViewById(R.id.chatView);

        userId = getIntent().getIntExtra("USER_ID", -1);
        myUsername = getIntent().getStringExtra("USERNAME");
        String theirUsername = getIntent().getStringExtra("THEIR_USERNAME");

        fetchFriendId(theirUsername);
    }

    private void fetchFriendId(String username) {
        String url = "http://coms-3090-045.class.las.iastate.edu:8080/api/accounts/username/" + username;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        friendId = response.getInt("id");
                        connectWebSocket();
                    } catch (JSONException e) {
//                        Toast.makeText(this, "Error parsing user data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    String message = "Error finding user";
                    if (error.networkResponse != null && error.networkResponse.statusCode == 404) {
                        message = "User not found";
                    }
//                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void connectWebSocket() {
        try {
            Log.d("user ID: ", String.valueOf(userId));
            Log.d("friend user ID: ", String.valueOf(friendId));



            URI uri = new URI("ws://coms-3090-045.class.las.iastate.edu:8080/chat/" + userId + "/" + friendId);

            webSocketClient = new ChatWebSocketClient(uri, new ChatWebSocketListener() {
                @Override
                public void onOpen(ServerHandshake handshakedata) {
//                    runOnUiThread(() -> Toast.makeText(ChatActivity.this, "Connected", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onMessage(String message) {
                    runOnUiThread(() -> chatView.append(message + "\n"));
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
//                    runOnUiThread(() -> Toast.makeText(ChatActivity.this, "Disconnected", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onError(Exception ex) {
                    Log.e(TAG, "WebSocket error", ex);
//                    runOnUiThread(() -> Toast.makeText(ChatActivity.this, "Connection error", Toast.LENGTH_SHORT).show());
                }
            });

            webSocketClient.connect();

            sendButton.setOnClickListener(v -> {
                String message = messageInput.getText().toString().trim();
                if (!message.isEmpty() && webSocketClient != null && webSocketClient.isOpen()) {
                    webSocketClient.send(message);
                    chatView.append("Me: " + message + "\n");
                    messageInput.setText("");
                }
            });
            prevButton.setOnClickListener(v -> {
                // Extract user data from response

                // Start HomeActivity with user data
                Intent intent = new Intent(this, HomeActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("USERNAME", myUsername);
                Log.d("my username: ", myUsername);
                startActivity(intent);
                finish();  // Close MainActivity

            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webSocketClient != null) {
            webSocketClient.close();
        }
    }
}
