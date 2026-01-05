package edu.iastate.coms309.trading;

import edu.iastate.coms309.account.Account;
import edu.iastate.coms309.usercard.UserCard;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
public class Trade {

    public enum TradeStatus {
        PENDING,
        USER1_ACCEPTED,
        USER2_ACCEPTED,
        COMPLETED,
        REJECTED,
        CANCELLED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user1_id", nullable = false)
    private Account user1;

    @ManyToOne
    @JoinColumn(name = "user2_id", nullable = false)
    private Account user2;

    @ManyToOne
    @JoinColumn(name = "user1_card_id")
    private UserCard user1Card;

    @ManyToOne
    @JoinColumn(name = "user2_card_id")
    private UserCard user2Card;

    @Enumerated(EnumType.STRING)
    private TradeStatus status = TradeStatus.PENDING;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Account getUser1() {
        return user1;
    }

    public void setUser1(Account user1) {
        this.user1 = user1;
    }

    public Account getUser2() {
        return user2;
    }

    public void setUser2(Account user2) {
        this.user2 = user2;
    }

    public UserCard getUser1Card() {
        return user1Card;
    }

    public void setUser1Card(UserCard user1Card) {
        this.user1Card = user1Card;
    }

    public UserCard getUser2Card() {
        return user2Card;
    }

    public void setUser2Card(UserCard user2Card) {
        this.user2Card = user2Card;
    }

    public TradeStatus getStatus() {
        return status;
    }

    public void setStatus(TradeStatus status) {
        this.status = status;
    }

    //These got created for me, no idea why. Maybe lombok.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Trade trade = (Trade) o;
        return Objects.equals(id, trade.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}