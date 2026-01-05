package edu.iastate.coms309.dot;
import jakarta.persistence.*;

@Entity
public class MapDot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int associatedCardDex;
    private char rarity; // Change to String if needed
    private double latitude;
    private double longitude;
    private boolean available;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getCard() {
        return associatedCardDex;
    }

    public void setCard(int dex) {
        this.associatedCardDex = dex;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double lat) {
        this.latitude = lat;
    }

    public char getRarity() {
        return rarity;
    }

    public void setRarity(char rarity) {
        this.rarity = rarity;
    }

    public double getLongitude(){
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailableTrue() {
        this.available = true;
    }


    public void setAvailableFalse() {
        this.available = false;
    }

}
