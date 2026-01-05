package com.example.frontend;

import org.java_websocket.handshake.ServerHandshake;
import com.google.android.gms.maps.model.LatLng;

/**
 * Interface defining methods for handling card collection WebSocket events.
 */
public interface MapWebSocketListener {
    /**
     * Called when the WebSocket connection is successfully opened.
     */
    void onWebSocketOpen(ServerHandshake handshakedata);

    /**
     * Called when a card-related WebSocket message is received.
     * Messages will be JSON strings containing card updates.
     */
    void onCardAppeared(int cardId, String cardName, LatLng location, char rarity);
    
    /**
     * Called when a card has been collected by any user.
     */
    void onCardCollected(int cardId, int collectorUserId);
    
    /**
     * Called when a card's location or status is updated.
     */
    void onCardUpdated(int cardId, LatLng newLocation, String newStatus);

    /**
     * Called when the WebSocket connection is closed.
     */
    void onWebSocketClose(int code, String reason, boolean remote);

    /**
     * Called when an error occurs in the WebSocket communication.
     */
    void onWebSocketError(Exception ex);
}