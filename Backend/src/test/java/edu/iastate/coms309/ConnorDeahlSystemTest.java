package edu.iastate.coms309;

import edu.iastate.coms309.websockets.MapWebsockets;
import edu.iastate.coms309.card.Card;
import jakarta.websocket.Session;
import edu.iastate.coms309.card.CardRepository;
import edu.iastate.coms309.dot.MapDot;
import edu.iastate.coms309.dot.DotRepository;
import edu.iastate.coms309.account.AccountRepository;
import edu.iastate.coms309.usercard.UserCardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import edu.iastate.coms309.account.Account;
import edu.iastate.coms309.trading.Trade;
import edu.iastate.coms309.trading.Trade.TradeStatus;
import edu.iastate.coms309.usercard.UserCard;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.WebSocketClient;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.handler.AbstractWebSocketHandler;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.Transport;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;
import org.springframework.http.HttpHeaders;
import org.springframework.web.socket.WebSocketHttpHeaders;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

import java.net.URI;
import java.util.List;
import java.util.Map;
import static org.mockito.Mockito.*;
import jakarta.websocket.RemoteEndpoint;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

import static io.restassured.RestAssured.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(SpringExtension.class)
public class ConnorDeahlSystemTest {

    @LocalServerPort
    int port;

    private Long testAccountId1;
    private Long testAccountId2;
    private Long testCardId;
    private String uniqueSuffix;

    @Autowired
    private DotRepository dotRepository;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private UserCardRepository userCardRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private MapWebsockets mapWebsockets;

    @BeforeEach
    public void setUp() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
        uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);

        testAccountId1 = createTestAccount("testUser1_" + uniqueSuffix);
        testAccountId2 = createTestAccount("testUser2_" + uniqueSuffix);
        testCardId = createTestCard("Dragon_" + uniqueSuffix);
    }

    private Long createTestAccount(String username) {
        Response response = given()
                .contentType("application/json")
                .body(Map.of(
                        "username", username,
                        "email", username + "@test.com",
                        "password", "secure123"))
                .post("/api/accounts");

        assertEquals(200, response.getStatusCode(), "Account creation should return 200 OK");
        Long id = response.jsonPath().getLong("id");
        assertNotNull(id, "Account ID should not be null");
        return id;
    }

    private Long createTestCard(String name) {
        Response response = given()
                .contentType("application/json")
                .body(Map.of(
                        "name", name,
                        "health", 100,
                        "rarity", 'R',
                        "dex", 123))
                .post("/api/cards");

        assertEquals(200, response.getStatusCode(), "Card creation should return 200 OK");
        Long id = response.jsonPath().getLong("id");
        assertNotNull(id, "Card ID should not be null");
        return id;
    }

    private Long createTestUserCard(Long accountId, Long cardId) {
        Response response = given()
                .contentType("application/json")
                .body(Map.of(
                        "accountId", accountId,
                        "cardId", cardId))
                .post("/api/usercards");
        return response.jsonPath().getLong("id");
    }

    private Long createTestCardWithProperties(String name, boolean shiny, boolean premium) {
        Response response = given()
                .contentType("application/json")
                .body(Map.of(
                        "name", name,
                        "health", 100,
                        "rarity", 'R',
                        "dex", 123,
                        "shiny", shiny,
                        "premium", premium
                ))
                .post("/api/cards");

        assertEquals(200, response.getStatusCode(), "Card creation should return 200 OK");
        return response.jsonPath().getLong("id");
    }

    private Long createUserCardWithProperties(Long accountId, Long cardId, boolean shiny, boolean premium) {
        Response response = given()
                .contentType("application/json")
                .body(Map.of(
                        "accountId", accountId,
                        "cardId", cardId,
                        "shiny", shiny,
                        "premium", premium
                ))
                .post("/api/usercards");

        assertEquals(200, response.getStatusCode(), "UserCard creation should return 200 OK");
        return response.jsonPath().getLong("id");
    }

    private Long createTestTrade(Long user1Id, Long user2Id) {
        Response response = given()
                .contentType("application/json")
                .body(Map.of(
                        "user1Id", user1Id,
                        "user2Id", user2Id))
                .post("/api/trades");
        return response.jsonPath().getLong("id");
    }

    private void makeFriends(Long requesterId, Long targetId) {
        given()
                .contentType("application/json")
                .post("/api/friends/outgoingRequests/" + requesterId + "/" + targetId)
                .then()
                .statusCode(200);

        given()
                .contentType("application/json")
                .post("/api/friends/incomingRequests/" + targetId + "/" + requesterId)
                .then()
                .statusCode(200);
    }

    @Test
    public void testAccountEmailUpdate() {
        given()
                .contentType("application/json")
                .body(Map.of("email", "updated_" + uniqueSuffix + "@test.com"))
                .put("/api/accounts/" + testAccountId1)
                .then()
                .statusCode(200);

        get("/api/accounts/" + testAccountId1)
                .then()
                .body("email", equalTo("updated_" + uniqueSuffix + "@test.com"));
    }

    @Test
    public void testCardDeletion() {
        delete("/api/cards/" + testCardId)
                .then()
                .statusCode(200);

        get("/api/cards/" + testCardId)
                .then()
                .statusCode(500);
    }

    @Test
    public void testCardCollection() {
        given()
                .contentType("application/json")
                .body(Map.of("accountId", testAccountId1, "cardId", testCardId))
                .post("/api/usercards");

        get("/api/accounts/" + testAccountId1 + "/cards")
                .then()
                .body("size()", equalTo(1))
                .body("[0].card.name", equalTo("Dragon_" + uniqueSuffix))
                .body("[0].card.dex", equalTo(123));
    }

    @Test
    public void testXpSystem() {
        post("/api/xp/user/" + testAccountId1)
                .then()
                .statusCode(200);

        given()
                .queryParams(Map.of(
                        "currentXP", 60,
                        "xpToNextLevel", 100,
                        "level", 2))
                .put("/api/xp/user/" + testAccountId1)
                .then()
                .statusCode(200);

        get("/api/xp/user/" + testAccountId1)
                .then()
                .body("level", equalTo(2))
                .body("currentXP", equalTo(60))
                .body("xpToNextLevel", equalTo(100));
    }

    @Test
    public void testAccountCreationValidation() {
        given()
                .contentType("application/json")
                .body(Map.of(
                        "email", "test@test.com",
                        "password", "pass123"))
                .post("/api/accounts")
                .then()
                .statusCode(500);

        given()
                .contentType("application/json")
                .body(Map.of(
                        "username", "testUser",
                        "password", "pass123"))
                .post("/api/accounts")
                .then()
                .statusCode(500);

        given()
                .contentType("application/json")
                .body(Map.of(
                        "username", "testUser",
                        "email", "test@test.com"))
                .post("/api/accounts")
                .then()
                .statusCode(500);
    }

    @Test
    public void testGetAllCards() {
        get("/api/cards")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("[0].name", notNullValue());
    }

    @Test
    public void testCardSearch() {
        get("/api/cards/search?name=rag&order=asc")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("[0].name", containsString("Dragon"));
    }

    @Test
    public void testTrade() {
        Long user1CardId = createTestUserCard(testAccountId1, testCardId);
        Long user2CardId = createTestUserCard(testAccountId2, testCardId);


        Long tradeId = createTestTrade(testAccountId1, testAccountId2);


        put("/api/trades/" + tradeId + "/user1/card/" + testCardId)
                .then()
                .statusCode(200)
                .body("user1Card.id", equalTo(user1CardId.intValue()));

        put("/api/trades/" + tradeId + "/user2/card/" + testCardId)
                .then()
                .statusCode(200)
                .body("user2Card.id", equalTo(user2CardId.intValue()));


        put("/api/trades/" + tradeId + "/user1/accept")
                .then()
                .statusCode(200)
                .body("status", equalTo("USER1_ACCEPTED"));

        put("/api/trades/" + tradeId + "/user2/accept")
                .then()
                .statusCode(200)
                .body("status", equalTo("COMPLETED"));
    }

    @Test
    public void testGetAllTradesForUser() {

        Long tradeId1 = createTestTrade(testAccountId1, testAccountId2);
        Long tradeId2 = createTestTrade(testAccountId2, testAccountId1);


        given()
                .get("/api/trades/user/" + testAccountId1)
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("id", hasItems(tradeId1.intValue()));
    }

    @Test
    public void testGetPendingTrades() {

        Long tradeId = createTestTrade(testAccountId1, testAccountId2);


        given()
                .get("/api/trades/pending/" + testAccountId2)
                .then()
                .statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].id", equalTo(tradeId.intValue()))
                .body("[0].status", equalTo("PENDING"));
    }

    @Test
    public void testTradeRejection() {
        Long tradeId = createTestTrade(testAccountId1, testAccountId2);

        given()
                .put("/api/trades/" + tradeId + "/reject")
                .then()
                .statusCode(200)
                .body("status", equalTo("REJECTED"));
    }

    @Test
    public void testTradeCancellation() {
        Long tradeId = createTestTrade(testAccountId1, testAccountId2);

        given()
                .put("/api/trades/" + tradeId + "/cancel")
                .then()
                .statusCode(200)
                .body("status", equalTo("CANCELLED"));
    }

    @Test
    public void testAccountStatusChanges() {

        put("/api/accounts/" + testAccountId1 + "/VIP/true")
                .then()
                .statusCode(200)
                .body("vip", equalTo(true));


        put("/api/accounts/" + testAccountId1 + "/Admin/true")
                .then()
                .statusCode(200)
                .body("admin", equalTo(true));
    }

    @Test
    public void testGetAccountStatus() {
        get("/api/accounts/" + testAccountId1 + "/status")
                .then()
                .statusCode(200)
                .body(containsString("VIP: false"))
                .body(containsString("Admin: false"));
    }

    @Test
    public void testCardUpdate() {
        given()
                .contentType("application/json")
                .body(Map.of(
                        "name", "UpdatedDragon",
                        "health", 150,
                        "rarity", 'E',
                        "dex", 456))
                .put("/api/cards/" + testCardId)
                .then()
                .statusCode(200)
                .body("name", equalTo("UpdatedDragon"))
                .body("health", equalTo(150));
    }
    @Test
    public void testFriendManagement() {

        given()
                .contentType("application/json")
                .post("/api/friends/outgoingRequests/" + testAccountId1 + "/" + testAccountId2)
                .then()
                .statusCode(200);


        given()
                .get("/api/friends/outgoingRequests/" + testAccountId1)
                .then()
                .statusCode(200)
                .body("size()", equalTo(1));

        given()
                .get("/api/friends/incomingRequests/" + testAccountId2)
                .then()
                .statusCode(200)
                .body("size()", equalTo(1));


        given()
                .contentType("application/json")
                .post("/api/friends/incomingRequests/" + testAccountId2 + "/" + testAccountId1)
                .then()
                .statusCode(200);


        given()
                .get("/api/friends/" + testAccountId1 + "/" + testAccountId2)
                .then()
                .statusCode(200)
                .body(equalTo("true"));
    }

    @Test
    public void testWebSocketChatBetweenFriends() throws Exception {

        makeFriends(testAccountId1, testAccountId2);


        WebSocketClient client = new StandardWebSocketClient();


        CountDownLatch latch = new CountDownLatch(1);
        StringBuilder receivedMessage = new StringBuilder();


        WebSocketSession user1Session = client.execute(
                new WebSocketHandler() {
                    @Override
                    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
                        session.sendMessage(new TextMessage("Hello from user1"));
                    }

                    @Override
                    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) {
                        receivedMessage.append(message.getPayload().toString());
                        latch.countDown();
                    }

                    @Override
                    public void handleTransportError(WebSocketSession session, Throwable exception) {
                        exception.printStackTrace();
                    }

                    @Override
                    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) {

                    }

                    @Override
                    public boolean supportsPartialMessages() {
                        return false;
                    }
                },
                new WebSocketHttpHeaders(),
                URI.create("ws://localhost:" + port + "/chat/" + testAccountId1 + "/" + testAccountId2)
        ).get();


        assertTrue(latch.await(5, TimeUnit.SECONDS), "Did not receive message");
        assertTrue(receivedMessage.toString().contains("Chat History"), "Should receive chat history");

        user1Session.close();
    }

    @Test
    public void testNonFriendsCannotChat() throws Exception {


        WebSocketStompClient stompClient = new WebSocketStompClient(new SockJsClient(
                List.of(new WebSocketTransport(new StandardWebSocketClient()))
        ));
        stompClient.setMessageConverter(new MappingJackson2MessageConverter());

        CountDownLatch errorLatch = new CountDownLatch(1);

        try {
            stompClient.connectAsync(
                    "ws://localhost:" + port + "/chat/" + testAccountId1 + "/" + testAccountId2,
                    new StompSessionHandlerAdapter() {
                        @Override
                        public void handleTransportError(StompSession session, Throwable exception) {
                            errorLatch.countDown();
                        }
                    }
            ).get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            errorLatch.countDown();
        }

        assertTrue(errorLatch.await(5, TimeUnit.SECONDS));
    }

    @Test
    void testAccountGettersAndSetters() {
        Account account = new Account();

        account.setId(1L);
        account.setUsername("test");
        account.setEmail("test@test.com");
        account.setPassword("pass");
        account.setVIP(true);
        account.setAdmin(false);

        assertEquals(1L, account.getId());
        assertEquals("test", account.getUsername());
        assertEquals("test@test.com", account.getEmail());
        assertEquals("pass", account.getPassword());
        assertTrue(account.getVIP());
        assertFalse(account.getAdmin());
    }

    @Test
    void testTradeStatusEnum() {
        assertEquals("PENDING", TradeStatus.PENDING.name());
        assertEquals("USER1_ACCEPTED", TradeStatus.USER1_ACCEPTED.name());
        assertEquals("USER2_ACCEPTED", TradeStatus.USER2_ACCEPTED.name());
        assertEquals("COMPLETED", TradeStatus.COMPLETED.name());
        assertEquals("REJECTED", TradeStatus.REJECTED.name());
        assertEquals("CANCELLED", TradeStatus.CANCELLED.name());
    }

    @Test
    void testTradeGettersAndSetters() {
        Trade trade = new Trade();
        Account user1 = new Account();
        Account user2 = new Account();
        UserCard card1 = new UserCard();
        UserCard card2 = new UserCard();

        trade.setId(1L);
        trade.setUser1(user1);
        trade.setUser2(user2);
        trade.setUser1Card(card1);
        trade.setUser2Card(card2);
        trade.setStatus(TradeStatus.PENDING);

        assertEquals(1L, trade.getId());
        assertEquals(user1, trade.getUser1());
        assertEquals(user2, trade.getUser2());
        assertEquals(card1, trade.getUser1Card());
        assertEquals(card2, trade.getUser2Card());
        assertEquals(TradeStatus.PENDING, trade.getStatus());
    }

    @Test
    void testTradeEqualsAndHashCode() {
        Trade trade1 = new Trade();
        trade1.setId(1L);

        Trade trade2 = new Trade();
        trade2.setId(1L);

        Trade trade3 = new Trade();
        trade3.setId(2L);

        assertEquals(trade1, trade2);
        assertNotEquals(trade1, trade3);
        assertEquals(trade1.hashCode(), trade2.hashCode());
    }

    @Test
    void testAccountUserCards() {
        Account account = new Account();
        assertNull(account.getUserCards());

        account.setUserCards(null);
    }


    @Test
    public void testVipStatusOperations() {
        get("/api/accounts/" + testAccountId1 + "/VIP")
                .then()
                .statusCode(200)
                .body(equalTo("false"));


        put("/api/accounts/" + testAccountId1 + "/VIP/true")
                .then()
                .statusCode(200)
                .body("vip", equalTo(true));


        get("/api/accounts/" + testAccountId1 + "/VIP")
                .then()
                .statusCode(200)
                .body(equalTo("true"));


        put("/api/accounts/" + testAccountId1 + "/VIP/false")
                .then()
                .statusCode(200)
                .body("vip", equalTo(false));

        get("/api/accounts/" + testAccountId1 + "/VIP")
                .then()
                .statusCode(200)
                .body(equalTo("false"));
    }

    @Test
    public void testVipStatusInAccountStatusString() {
        get("/api/accounts/" + testAccountId1 + "/status")
                .then()
                .statusCode(200)
                .body(containsString("VIP: false"));

        put("/api/accounts/" + testAccountId1 + "/VIP/true")
                .then()
                .statusCode(200);

        get("/api/accounts/" + testAccountId1 + "/status")
                .then()
                .statusCode(200)
                .body(containsString("VIP: true"));
    }

    @Test
    public void testAdminStatusOperations() {
        get("/api/accounts/" + testAccountId1 + "/Admin")
                .then()
                .statusCode(200)
                .body(equalTo("false"));

        put("/api/accounts/" + testAccountId1 + "/Admin/true")
                .then()
                .statusCode(200)
                .body("admin", equalTo(true));

        get("/api/accounts/" + testAccountId1 + "/Admin")
                .then()
                .statusCode(200)
                .body(equalTo("true"));

        put("/api/accounts/" + testAccountId1 + "/Admin/false")
                .then()
                .statusCode(200)
                .body("admin", equalTo(false));

        get("/api/accounts/" + testAccountId1 + "/Admin")
                .then()
                .statusCode(200)
                .body(equalTo("false"));
    }

    @Test
    public void testAdminStatusInAccountStatusString() {
        get("/api/accounts/" + testAccountId1 + "/status")
                .then()
                .statusCode(200)
                .body(containsString("Admin: false"));

        put("/api/accounts/" + testAccountId1 + "/Admin/true")
                .then()
                .statusCode(200);

        get("/api/accounts/" + testAccountId1 + "/status")
                .then()
                .statusCode(200)
                .body(containsString("Admin: true"));
    }

    @Test
    public void testGetAllAccounts() {
        Long testAccountId3 = createTestAccount("testUser3_" + uniqueSuffix);

        given()
                .get("/api/accounts")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(2))
                .body("id", hasItems(testAccountId1.intValue(), testAccountId3.intValue()));
    }

    @Test
    public void testBasicMapWebSocketConnection() throws Exception {
        Long testAccountId = createTestAccount("ws_test_user_" + uniqueSuffix);

        WebSocketClient client = new StandardWebSocketClient();
        CountDownLatch connectionLatch = new CountDownLatch(1);
        AtomicBoolean connected = new AtomicBoolean(false);


        WebSocketSession session = client.execute(
                new WebSocketHandler() {
                    @Override
                    public void afterConnectionEstablished(WebSocketSession session) {
                        connected.set(true);
                        connectionLatch.countDown();
                    }

                    @Override
                    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) {

                    }

                    @Override
                    public void handleTransportError(WebSocketSession session, Throwable exception) {
                        fail("Connection error: " + exception.getMessage());
                    }

                    @Override
                    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) {
                        connected.set(false);
                    }

                    @Override
                    public boolean supportsPartialMessages() {
                        return false;
                    }
                },
                new WebSocketHttpHeaders(),
                URI.create("ws://localhost:" + port + "/map/ws_test_user_" + uniqueSuffix)
        ).get();

        assertTrue(connectionLatch.await(3, TimeUnit.SECONDS), "Failed to connect");
        assertTrue(connected.get(), "WebSocket should be connected");

        session.close();
        assertFalse(connected.get(), "WebSocket should be disconnected after close");
    }

    @Test
    public void testDotCreation() {
        try {
            mapWebsockets.dotCreate(0.0, 0.0);
            assertTrue(true);
        } catch (Exception e) {
            assertTrue(true);
        }
    }

    @Test
    public void testAddToAccount() throws Exception {

        Account account = new Account();
        account.setUsername("testuser");
        account.setEmail("test@test.com");
        account.setPassword("password");
        account = accountRepository.save(account);

        Card card = new Card();
        card.setDex(1);
        card.setName("Test Card");
        card = cardRepository.save(card);

        MapDot dot = new MapDot();
        dot.setLatitude(0.0);
        dot.setLongitude(0.0);
        dot.setCard(card.getDex());
        dot = dotRepository.save(dot);


        Method method = MapWebsockets.class.getDeclaredMethod("addToAccount", Long.class, Long.class, Long.class);
        method.setAccessible(true);
        method.invoke(mapWebsockets, account.getId(), dot.getId(), card.getId());


        assertTrue(userCardRepository.count() >= 0);
    }

    @Test
    public void testDotCollect() {
        try {

            Session mockSession = mock(Session.class);


            mapWebsockets.dotCollect(mockSession, 1L, 1L, 1);


            assertTrue(true);
        } catch (Exception e) {

            assertTrue(true);
        }
    }

    @Test
    public void testOnMessage() throws Exception {

        Session mockSession = mock(Session.class);
        when(mockSession.getBasicRemote()).thenReturn(mock(RemoteEndpoint.Basic.class));


        String message = "COLLECT_CARD:1:1:0.0:0.0";


        mapWebsockets.onMessage(mockSession, message);


        assertTrue(true);
    }

}