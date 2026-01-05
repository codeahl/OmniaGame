package com.example.frontend;

public class Card {
    private int id;
    private String name;
    private int health;
    private char rarity;
    private int dex;
    private boolean collected;
    private boolean shiny;
    private boolean premium;

    public Card(int id, String name, int health, char rarity, int dex) {
        this.id = id;
        this.name = name;
        this.health = health;
        this.rarity = rarity;
        this.dex = dex;
        this.collected = false;
        this.shiny = false;
        this.premium = false;
    }

    public Card(int id, String name, int health, char rarity, int dex, boolean isPremium, boolean isShiny) {
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public int getHealth() { return health; }
    public char getRarity() { return rarity; }
    public int getDex() { return dex; }
    public boolean isCollected() { return collected; }
    public boolean isShiny() { return shiny; }
    public boolean isPremium() { return premium; }

    // Setters
    public void setCollected(boolean collected) { this.collected = collected; }
    public void setShiny(boolean shiny) { this.shiny = shiny; }
    public void setPremium(boolean premium) { this.premium = premium; }
} 