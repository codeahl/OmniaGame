package edu.iastate.coms309.websockets;

import edu.iastate.coms309.account.Account;
import edu.iastate.coms309.account.AccountRepository;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.util.*;

@Controller
@ServerEndpoint(value = "/chat/{userId}/{friendId}")
public class ChatSocket {
    private static AccountRepository accountRepo;
    private static MessageRepository messageRepo;

    private static final Map<String, Session> activeSessions = new HashMap<>();
    private final Logger logger = LoggerFactory.getLogger(ChatSocket.class);

    @Autowired
    public void setAccountRepository(AccountRepository repo) {
        accountRepo = repo;
    }

    @Autowired
    public void setMessageRepository(MessageRepository repo) {
        messageRepo = repo;
    }

    @OnOpen
    public void onOpen(Session session,
                       @PathParam("userId") Long userId,
                       @PathParam("friendId") Long friendId) throws IOException {
        try {
            logger.info("Connecting: User {} to Friend {}", userId, friendId);

            // Fetch accounts with friends initialized
            Account user = accountRepo.findByIdWithFriends(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Account friend = accountRepo.findByIdWithFriends(friendId)
                    .orElseThrow(() -> new RuntimeException("Friend not found"));

            if (!areFriends(user, friend)) {
                logger.error("Users {} and {} are not friends", userId, friendId);
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Not friends"));
                return;
            }

            String sessionKey = userId + "-" + friendId;
            activeSessions.put(sessionKey, session);
            logger.info("Session stored: {}", sessionKey);

            session.getBasicRemote().sendText(getChatHistory(user, friend));

        } catch (Exception e) {
            logger.error("Connection failed: ", e);
            session.close(new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION, "Server error"));
        }
    }

    @OnMessage
    public void onMessage(Session session, String message,
                          @PathParam("userId") Long userId,
                          @PathParam("friendId") Long friendId) {
        try {
            Account sender = accountRepo.findById(userId).orElseThrow();
            Account receiver = accountRepo.findById(friendId).orElseThrow();

            // Save message
            Message msg = new Message(sender, receiver, message);
            messageRepo.save(msg);

            String receiverSessionKey = friendId + "-" + userId;
            Session receiverSession = activeSessions.get(receiverSessionKey);

            if (receiverSession != null && receiverSession.isOpen()) {
                receiverSession.getBasicRemote().sendText(sender.getUsername() + ": " + message);
                logger.info("Message sent to {}", receiverSessionKey);
            }
        } catch (Exception e) {
            logger.error("Failed to process message: ", e);
        }
    }

    @OnClose
    public void onClose(@PathParam("userId") Long userId,
                        @PathParam("friendId") Long friendId) {
        String sessionKey = userId + "-" + friendId;
        activeSessions.remove(sessionKey);
        logger.info("Disconnected: {}", sessionKey);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        logger.error("WebSocket error: ", throwable);
    }

    private String getChatHistory(Account user1, Account user2) {
        try {
            List<Message> messages = messageRepo.findMessagesBetweenUsers(user1, user2);
            StringBuilder sb = new StringBuilder("Chat History:\n");
            messages.forEach(msg -> sb.append(msg.getSender().getUsername())
                    .append(": ")
                    .append(msg.getContent())
                    .append("\n"));
            return sb.toString();
        } catch (Exception e) {
            logger.error("Error loading chat history: ", e);
            return "Error loading history";
        }
    }

    private boolean areFriends(Account a, Account b) {
        // Check if both users have each other's IDs in their friends list
        boolean aHasB = a.getFriends().stream()
                .anyMatch(friend -> friend.getId().equals(b.getId()));

        boolean bHasA = b.getFriends().stream()
                .anyMatch(friend -> friend.getId().equals(a.getId()));

        return aHasB && bHasA;
    }
}