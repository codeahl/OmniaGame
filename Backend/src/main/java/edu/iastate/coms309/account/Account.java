package edu.iastate.coms309.account;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.iastate.coms309.displaycards.DisplayCards;
import edu.iastate.coms309.usercard.UserCard;
import jakarta.persistence.*;
import java.util.List;

@Entity
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username;
    @Column(unique = true)
    private String email;
    private String password;
    private boolean vip = false;
    private boolean admin = false;


    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore // Prevents the userCards field from being serialized
    private List<DisplayCards> displayCard;

    @ManyToMany
    @JoinTable(
            name = "friends",
            joinColumns = @JoinColumn(name = "account"),
            inverseJoinColumns = @JoinColumn(name = "friends")
    )
    @JsonIgnore
    private List<Account> userFriends;

    @ManyToMany
    @JoinTable(
            name = "incomingFriendRequests",
            joinColumns = @JoinColumn(name = "account"),
            inverseJoinColumns = @JoinColumn(name = "incoming requests")
    )
    @JsonIgnore
    private List<Account> incomingRequests;

    @ManyToMany
    @JoinTable(
            name = "outgoingFriendRequests",
            joinColumns = @JoinColumn(name = "account"),
            inverseJoinColumns = @JoinColumn(name = "outgoing requests")
    )
    @JsonIgnore
    private List<Account> outgoingRequests;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore // Prevents the userCards field from being serialized
    private List<UserCard> userCards;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public List<UserCard> getUserCards() {
        return userCards;
    }

    public void setUserCards(List<UserCard> userCards) {
        this.userCards = userCards;
    }

    @JsonIgnore
    public List<Account> getFriends() {
        return userFriends;
    }

    public void setFriends(List<Account> userFriends) {
        this.userFriends = userFriends;
    }

    @JsonIgnore
    public List<Account> getIncomingRequests() {
        return incomingRequests;
    }

    public void setIncomingRequests(List<Account> incomingRequests) {
        this.incomingRequests = incomingRequests;
    }

    @JsonIgnore
    public List<Account> getOutgoingRequests() {
        return outgoingRequests;
    }

    public void setOutgoingRequests(List<Account> outgoingRequests) {
        this.outgoingRequests = outgoingRequests;

    }

    public List<DisplayCards> getDisplayCards() {
        return displayCard;
    }

    public void setVIP(boolean vip) {
        this.vip = vip;
    }

    public boolean getVIP() {
        return vip;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public boolean getAdmin() {
        return admin;
    }

}