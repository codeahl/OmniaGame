package edu.iastate.coms309.websockets;

import edu.iastate.coms309.account.Account;
import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sender_id")
    private Account sender;

    @ManyToOne
    @JoinColumn(name = "receiver_id")
    private Account receiver;

    @Lob
    private String content;

    @Temporal(TemporalType.TIMESTAMP)
    private Date sent = new Date();

    public Message() {}

    public Message(Account sender, Account receiver, String content) {
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
    }

    // Manual getters
    public Account getSender() { return sender; }
    public Account getReceiver() { return receiver; }
    public String getContent() { return content; }
    public Date getSent() { return sent; }

    // Setters
    public void setSender(Account sender) { this.sender = sender; }
    public void setReceiver(Account receiver) { this.receiver = receiver; }
    public void setContent(String content) { this.content = content; }
    public void setSent(Date sent) { this.sent = sent; }
}