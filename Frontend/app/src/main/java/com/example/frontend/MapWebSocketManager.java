package com.example.frontend;

import android.util.Log;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONObject;
import java.net.URI;

/**
 * Singleton WebSocket manager for handling real-time card collection updates.
 * This class:
 * 1. Manages WebSocket connection to the server
 * 2. Handles sending and receiving card-related messages
 * 3. Notifies listeners of card events (appearance, collection, updates)
 * 4. Implements a singleton pattern to ensure single connection instance
 */
public class MapWebSocketManager {
    /** Tag used for logging */
    private static final String TAG = "MapWebSocket";
    /** Singleton instance of the manager */
    private static MapWebSocketManager instance;
    /** WebSocket client for communication */
    private MapWebSocketClient webSocketClient;
    /** Listener for WebSocket events */
    private MapWebSocketListener listener;

    /**
     * Private constructor to enforce singleton pattern.
     */
    private MapWebSocketManager() {}

    /**
     * Returns the singleton instance of MapWebSocketManager.
     * Creates a new instance if one doesn't exist.
     *
     * @return The singleton instance of MapWebSocketManager
     */
    public static synchronized MapWebSocketManager getInstance() {
        if (instance == null) {
            instance = new MapWebSocketManager();
        }
        return instance;
    }

    /**
     * Sets the listener for WebSocket events.
     * The listener will be notified of all card-related events.
     *
     * @param listener The listener to receive WebSocket events
     */
    public void setListener(MapWebSocketListener listener) {
        this.listener = listener;
    }

    /**
     * Establishes a WebSocket connection to the specified server URL.
     * Creates a new WebSocket client and attempts to connect.
     *
     * @param serverUrl The WebSocket server URL to connect to
     */
    public void connect(String serverUrl) {
        try {
            URI serverUri = URI.create(serverUrl);
            webSocketClient = new MapWebSocketClient(serverUri);
            webSocketClient.connect();
        } catch (Exception e) {
            Log.e(TAG, "Error connecting to WebSocket", e);
        }
    }

    /**
     * Sends a card collection request to the server.
     * The request includes the card ID, user ID, and location coordinates.
     *
     * @param cardId The ID of the card to collect
     * @param userId The ID of the user collecting the card
     * @param latitude The latitude coordinate of the collection
     * @param longitude The longitude coordinate of the collection
     */
    public void sendCollectCardRequest(int cardId, int userId, double latitude, double longitude) {
        try {
            // Format: "COLLECT_CARD:userId:cardId:latitude:longitude"
            String message = String.format("COLLECT_CARD:%d:%d:%.6f:%.6f", 
                userId, cardId, latitude, longitude);
            sendMessage(message);
        } catch (Exception e) {
            Log.e(TAG, "Error sending collect card request", e);
        }
    }

    /**
     * Sends a message through the WebSocket connection.
     * Verifies the connection is open before sending.
     *
     * @param message The message to send
     */
    private void sendMessage(String message) {
        if (webSocketClient != null && webSocketClient.isOpen()) {
            webSocketClient.send(message);
        } else {
            Log.e(TAG, "WebSocket is not connected");
        }
    }

    /**
     * Closes the WebSocket connection.
     * Called when the connection is no longer needed.
     */
    public void disconnect() {
        if (webSocketClient != null) {
            webSocketClient.close();
        }
    }

    /**
     * Inner class implementing the WebSocket client functionality.
     * Handles all WebSocket events and message processing.
     */
    private class MapWebSocketClient extends WebSocketClient {
        /**
         * Constructs a new WebSocket client with the specified server URI.
         *
         * @param serverUri The URI of the WebSocket server
         */
        private MapWebSocketClient(URI serverUri) {
            super(serverUri);
        }

        /**
         * Called when the WebSocket connection is established.
         * Notifies the listener of the successful connection.
         *
         * @param handshakedata The handshake data from the server
         */
        @Override
        public void onOpen(ServerHandshake handshakedata) {
            Log.d(TAG, "WebSocket Connected");
            if (listener != null) {
                listener.onWebSocketOpen(handshakedata);
            }
        }

        /**
         * Processes incoming WebSocket messages.
         * Parses JSON messages and notifies the listener of card events:
         * - CARD_APPEARED: A new card has appeared on the map
         * - CARD_COLLECTED: A card has been collected by a user
         * - CARD_UPDATED: A card's status or location has changed
         *
         * @param message The received WebSocket message
         */
        @Override
        public void onMessage(String message) {
            Log.d(TAG, "Received message: " + message);
            try {
                JSONObject data = new JSONObject(message);
                String action = data.getString("action");
                
                switch (action) {
                    case "CARD_APPEARED":
                        if (listener != null) {
                            listener.onCardAppeared(
                                data.getInt("cardId"),
                                data.getString("cardName"),
                                new com.google.android.gms.maps.model.LatLng(
                                    data.getDouble("latitude"),
                                    data.getDouble("longitude")
                                ),
                                data.getString("rarity").charAt(0)
                            );
                        }
                        break;
                        
                    case "CARD_COLLECTED":
                        if (listener != null) {
                            listener.onCardCollected(
                                data.getInt("cardId"),
                                data.getInt("collectorUserId")
                            );
                        }
                        break;
                        
                    case "CARD_UPDATED":
                        if (listener != null) {
                            listener.onCardUpdated(
                                data.getInt("cardId"),
                                new com.google.android.gms.maps.model.LatLng(
                                    data.getDouble("latitude"),
                                    data.getDouble("longitude")
                                ),
                                data.getString("status")
                            );
                        }
                        break;
                }
            } catch (Exception e) {
                Log.e(TAG, "Error processing WebSocket message", e);
            }
        }

        /**
         * Called when the WebSocket connection is closed.
         * Notifies the listener of the connection closure.
         *
         * @param code The status code indicating why the connection was closed
         * @param reason A description of why the connection was closed
         * @param remote Whether the closure was initiated by the remote endpoint
         */
        @Override
        public void onClose(int code, String reason, boolean remote) {
            Log.d(TAG, "WebSocket Closed: " + reason);
            if (listener != null) {
                listener.onWebSocketClose(code, reason, remote);
            }
        }

        /**
         * Called when a WebSocket error occurs.
         * Logs the error and notifies the listener.
         *
         * @param ex The exception that caused the error
         */
        @Override
        public void onError(Exception ex) {
            Log.e(TAG, "WebSocket Error", ex);
            if (listener != null) {
                listener.onWebSocketError(ex);
            }
        }
    }
}