package com.example.frontend;

import com.google.android.gms.maps.model.LatLng;

public class CardData {
    private int cardId;
    private char rarity;
    private LatLng location;
    private boolean collected;

    public CardData(int cardId, char rarity) {
        this.cardId = cardId;
        this.rarity = rarity;
        this.collected = false;
    }

    public int getCardId() {
        return cardId;
    }

    public char getRarity() {
        return rarity;
    }

    public LatLng getLocation() {
        return location;
    }

    public void setLocation(LatLng location) {
        this.location = location;
    }

    public boolean isCollected() {
        return collected;
    }

    public void setCollected(boolean collected) {
        this.collected = collected;
    }
} 