package edu.iastate.coms309.usercard;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.iastate.coms309.account.Account;
import edu.iastate.coms309.card.Card;
import jakarta.persistence.*;

@Entity
public class UserCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    @JsonIgnore // Prevents the account field from being serialized
    private Account account;

    @ManyToOne
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    private boolean shiny = false;
    private boolean premium = false;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public Card getCard() {
        return card;
    }

    public void setCard(Card card) {
        this.card = card;
    }

    public void setShiny(boolean shiny) {
        this.shiny = shiny;
    }

    public boolean getShiny() {
        return shiny;
    }

    public void setPremium(boolean premium) {
        this.premium = premium;
    }

    public boolean getPremium() {
        return premium;
    }
}