package edu.iastate.coms309.xp;

import edu.iastate.coms309.account.Account;
import jakarta.persistence.*;

@Entity
@Table(name = "xp")
public class XP {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private Account user;

    @Column(name = "current_xp")
    private int currentXP;

    @Column(name = "xp_to_next_level")
    private int xpToNextLevel;

    @Column(name = "level")
    private int level;

    public XP() {}

    public XP(Account user, int currentXP, int xpToNextLevel, int level) {
        this.user = user;
        this.currentXP = currentXP;
        this.xpToNextLevel = xpToNextLevel;
        this.level = level;
    }

    // Getters/Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Account getUser() { return user; }
    public void setUser(Account user) { this.user = user; }

    public int getCurrentXP() { return currentXP; }
    public void setCurrentXP(int currentXP) { this.currentXP = currentXP; }

    public int getXpToNextLevel() { return xpToNextLevel; }
    public void setXpToNextLevel(int xpToNextLevel) { this.xpToNextLevel = xpToNextLevel; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
}