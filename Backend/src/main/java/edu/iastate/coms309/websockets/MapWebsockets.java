package edu.iastate.coms309.websockets;

import java.io.IOException;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Random;

import edu.iastate.coms309.account.Account;
import edu.iastate.coms309.account.AccountRepository;
import edu.iastate.coms309.card.Card;
import edu.iastate.coms309.card.CardRepository;
import edu.iastate.coms309.dot.MapDot;
import edu.iastate.coms309.dot.DotRepository;
import edu.iastate.coms309.usercard.UserCard;
import edu.iastate.coms309.usercard.UserCardRepository;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

@Controller
@ServerEndpoint("/map/{username}")
public class MapWebsockets {

    private static DotRepository dotRepository;
    private static AccountRepository accountRepository;
    private static CardRepository cardRepository;
    private static UserCardRepository userCardRepository;

    // Store all socket session and their corresponding username
    private static Map<Session, String> sessionUsernameMap = new Hashtable<>();
    private static Map<String, Session> usernameSessionMap = new Hashtable<>();

    // server side logger
    private final Logger logger = LoggerFactory.getLogger(MapWebsockets.class);

    @Autowired
    public void setDotRepository(DotRepository repo) {
        MapWebsockets.dotRepository = repo;
    }

    @Autowired
    public void setAccountRepository(AccountRepository repo) {
        MapWebsockets.accountRepository = repo;
    }

    @Autowired
    public void setCardRepository(CardRepository repo) {
        MapWebsockets.cardRepository = repo;
    }

    @Autowired
    public void setUserCardRepository(UserCardRepository repo) {
        MapWebsockets.userCardRepository = repo;
    }

    /**
     * This method is called when a new WebSocket connection is established.
     *
     * @param session  represents the WebSocket session for the connected user.
     * @param username username specified in path parameter.
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("username") String username) throws IOException {
        // server side log
        logger.info("[onOpen] " + username);

        // Handle the case of a duplicate username
        if (usernameSessionMap.containsKey(username)) {
            session.getBasicRemote().sendText("Username already exists");
            session.close();
        } else {
            // map current session with username
            sessionUsernameMap.put(session, username);
            usernameSessionMap.put(username, session);

            // Check total number of dots and create new ones if needed
            if (dotRepository != null) {
                List<MapDot> allDots = dotRepository.findAll();
                if (allDots.size() < 10) {
                    // Create 1-2 new dots
                    Random rand = new Random();
                    int numNewDots = rand.nextInt(2) + 1; // Randomly choose 1 or 2
                    
                    for (int i = 0; i < numNewDots && allDots.size() + i < 10; i++) {
                        // Generate random coordinates around Iowa State
                        double latitude = 42.0266 + (rand.nextDouble() * 0.02 - 0.01); // ±0.01 degrees
                        double longitude = -93.6466 + (rand.nextDouble() * 0.02 - 0.01); // ±0.01 degrees
                        
                        // Create the dot
                        MapDot newDot = new MapDot();
                        newDot.setLatitude(latitude);
                        newDot.setLongitude(longitude);
                        
                        // Set rarity and card
                        int cardOdds = rand.nextInt(50);
                        Card card;
                        if (cardOdds < 29) {        // Common
                            int choiceOfCard = rand.nextInt(50) + 1;
                            newDot.setAvailableTrue();
                            newDot.setRarity('C');
                            card = cardRepository.findByDex(choiceOfCard)
                                    .orElseThrow(() -> new RuntimeException("Card not found"));
                            newDot.setCard(card.getDex());
                        } else if (cardOdds < 42) { // Uncommon
                            int choiceOfCard = rand.nextInt(25) + 51;
                            newDot.setAvailableTrue();
                            newDot.setRarity('U');
                            card = cardRepository.findByDex(choiceOfCard)
                                    .orElseThrow(() -> new RuntimeException("Card not found"));
                            newDot.setCard(card.getDex());
                        } else if (cardOdds < 49) { // Rare
                            int choiceOfCard = rand.nextInt(20) + 76;
                            newDot.setAvailableTrue();
                            newDot.setRarity('R');
                            card = cardRepository.findByDex(choiceOfCard)
                                    .orElseThrow(() -> new RuntimeException("Card not found"));
                            newDot.setCard(card.getDex());
                        } else {                    // Legendary
                            int choiceOfCard = rand.nextInt(5) + 96;
                            newDot.setAvailableTrue();
                            newDot.setRarity('L');
                            card = cardRepository.findByDex(choiceOfCard)
                                    .orElseThrow(() -> new RuntimeException("Card not found"));
                            newDot.setCard(card.getDex());
                        }
                        
                        dotRepository.save(newDot);
                        logger.info("Created new dot at ({}, {}) with rarity {}", 
                                  latitude, longitude, newDot.getRarity());
                        
                        // Notify all clients about the new dot
                        String response = String.format(
                            "{\"action\":\"CARD_APPEARED\",\"cardId\":%d,\"cardName\":\"%s\",\"latitude\":%.6f,\"longitude\":%.6f,\"rarity\":\"%c\"}",
                            newDot.getCard(), card.getName(), latitude, longitude, newDot.getRarity()
                        );
                        for (Session s : sessionUsernameMap.keySet()) {
                            s.getBasicRemote().sendText(response);
                        }
                    }
                }
            } else {
                logger.error("DotRepository is null!");
                session.getBasicRemote().sendText("Server error: repositories not initialized");
                session.close();
            }
        }
    }

    public void dotCreate(double latitude, double longitude) {
        MapDot newDot = new MapDot();
        newDot.setLatitude(latitude);
        newDot.setLongitude(longitude);
        Random rand = new Random();
        int cardOdds = rand.nextInt(50);
        if (cardOdds < 29)  {        /// Common
            int choiceOfCard = rand.nextInt(50) + 1;
            newDot.setAvailableTrue();
            newDot.setRarity('C');
            Card card = cardRepository.findByDex(choiceOfCard)
                    .orElseThrow(() -> new RuntimeException("Card not found"));
            newDot.setCard(card.getDex());
        }
        else if (cardOdds < 42) {      /// Uncommon
            int choiceOfCard = rand.nextInt(25) + 51;
            newDot.setAvailableTrue();
            newDot.setRarity('U');
            Card card = cardRepository.findByDex(choiceOfCard)
                    .orElseThrow(() -> new RuntimeException("Card not found"));
            newDot.setCard(card.getDex());
        }
        else if (cardOdds < 49) {     /// Rare
            int choiceOfCard = rand.nextInt(20) + 76;
            newDot.setAvailableTrue();
            newDot.setRarity('R');
            Card card = cardRepository.findByDex(choiceOfCard)
                    .orElseThrow(() -> new RuntimeException("Card not found"));
            newDot.setCard(card.getDex());
        }
        else {                  /// Legendary
            int choiceOfCard = rand.nextInt(5) + 96;
            newDot.setAvailableTrue();
            newDot.setRarity('L');
            Card card = cardRepository.findByDex(choiceOfCard)
                    .orElseThrow(() -> new RuntimeException("Card not found"));
            newDot.setCard(card.getDex());
        }
        dotRepository.save(newDot);
    }

    @OnMessage
    public void onMessage(Session session, String message) throws IOException {
        try {
            // Parse the message (format: "COLLECT_CARD:userId:cardId:latitude:longitude")
            String[] parts = message.split(":");
            if (parts.length == 5 && "COLLECT_CARD".equals(parts[0])) {
                Long userId = Long.parseLong(parts[1]);
                Long cardId = Long.parseLong(parts[2]);
                double latitude = Double.parseDouble(parts[3]);
                double longitude = Double.parseDouble(parts[4]);
                
                logger.info("Attempting to collect card at location: ({}, {})", latitude, longitude);
                
                // Find the dot at this location
                List<MapDot> dots = dotRepository.findAll();
                MapDot targetDot = null;
                for (MapDot dot : dots) {
                    if (Math.abs(dot.getLatitude() - latitude) < 0.0001 && 
                        Math.abs(dot.getLongitude() - longitude) < 0.0001) {
                        targetDot = dot;
                        logger.info("Found dot with ID: {} at location: ({}, {})", 
                            dot.getId(), dot.getLatitude(), dot.getLongitude());
                        break;
                    }
                }
                
                if (targetDot != null && targetDot.isAvailable()) {
                    logger.info("Dot is available for collection. Adding to user's collection...");
                    
                    // Add card to user's collection
                    UserCard userCard = new UserCard();
                    userCard.setAccount(accountRepository.findById(userId)
                            .orElseThrow(() -> new RuntimeException("Account not found")));
                    userCard.setCard(cardRepository.findByDex(targetDot.getCard())
                            .orElseThrow(() -> new RuntimeException("Card not found")));
                    userCardRepository.save(userCard);
                    logger.info("Card added to user's collection");
                    
                    // Delete the dot from the database
                    logger.info("Attempting to delete dot with ID: {}", targetDot.getId());
                    dotRepository.delete(targetDot);
                    logger.info("Dot deleted from database");
                    
                    // Verify deletion
                    if (dotRepository.findById(targetDot.getId()).isEmpty()) {
                        logger.info("Verification: Dot successfully deleted");
                    } else {
                        logger.error("Verification: Dot still exists in database!");
                    }
                    
                    // Notify all clients with JSON format
                    String response = String.format(
                        "{\"action\":\"CARD_COLLECTED\",\"cardId\":%d,\"collectorUserId\":%d}",
                        targetDot.getCard(), userId
                    );
                    for (Session s : sessionUsernameMap.keySet()) {
                        s.getBasicRemote().sendText(response);
                    }
                    logger.info("Notified all clients of card collection");
                } else {
                    logger.warn("Dot not found or not available for collection");
                }
            }
        } catch (Exception e) {
            logger.error("Error processing message: " + e.getMessage(), e);
        }
    }

    public void dotCollect(Session session, Long aid, Long dot, int cid) throws IOException {
        MapDot thisDot = dotRepository.findById(dot)
                .orElseThrow(() -> new RuntimeException("Dot not found"));
        String username = sessionUsernameMap.get(session);
        logger.info("[dotCollected] " + username + " collected card with ID: " + dot);
        
        // Add card to user's collection
        UserCard userCard = new UserCard();
        userCard.setAccount(accountRepository.findById(aid)
                .orElseThrow(() -> new RuntimeException("Account not found")));
        userCard.setCard(cardRepository.findByDex(cid)
                .orElseThrow(() -> new RuntimeException("Card not found")));
        userCardRepository.save(userCard);
        
        // Delete the dot from the database
        dotRepository.delete(thisDot);
        
        // Notify all clients with JSON format
        String response = String.format(
            "{\"action\":\"CARD_COLLECTED\",\"cardId\":%d,\"collectorUserId\":%d}",
            cid, aid
        );
        for (Session s : sessionUsernameMap.keySet()) {
            s.getBasicRemote().sendText(response);
        }
    }

    /**
     * Handles the closure of a WebSocket connection.
     *
     * @param session The WebSocket session that is being closed.
     */
    @OnClose
    public void onClose(Session session) throws IOException {

        // get the username from session-username mapping
        String username = sessionUsernameMap.get(session);

        // server side log
        logger.info("[onClose] " + username);

        // remove user from memory mappings
        sessionUsernameMap.remove(session);
        usernameSessionMap.remove(username);

    }

    /**
     * Handles WebSocket errors that occur during the connection.
     *
     * @param session   The WebSocket session where the error occurred.
     * @param throwable The Throwable representing the error condition.
     */
    @OnError
    public void onError(Session session, Throwable throwable) {

        // get the username from session-username mapping
        String username = sessionUsernameMap.get(session);

        // do error handling here
        logger.info("[onError]" + username + ": " + throwable.getMessage());
    }


    private void addToAccount(Long aid, Long did, Long cid) {
        MapDot dot = dotRepository.findById(did)
                .orElseThrow(() -> new RuntimeException("Dot not found"));
        Account account = accountRepository.findById(aid)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        Card card = cardRepository.findById(cid)
                .orElseThrow(() -> new RuntimeException("Card not found"));
        UserCard userCard = new UserCard();
        userCard.setAccount(account);
        userCard.setCard(card);
        userCardRepository.save(userCard);
    }


}

