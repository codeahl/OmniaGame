package com.example.frontend;

import android.util.Log;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

public class ChatWebSocketClient extends WebSocketClient {

    private ChatWebSocketListener listener;

    public ChatWebSocketClient(URI serverUri, ChatWebSocketListener listener) {
        super(serverUri);
        this.listener = listener;
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        Log.d("WebSocket", "Connected");
        if (listener != null) listener.onOpen(handshakedata);
    }

    @Override
    public void onMessage(String message) {
        Log.d("WebSocket", "Incoming: " + message);
        Log.d("WebSocket", "Received: " + message);
        if (listener != null) listener.onMessage(message);
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        Log.d("WebSocket", "Closed: " + reason);
        if (listener != null) listener.onClose(code, reason, remote);
    }

    @Override
    public void onError(Exception ex) {
        Log.e("WebSocket", "Error", ex);
        if (listener != null) listener.onError(ex);
    }
}
