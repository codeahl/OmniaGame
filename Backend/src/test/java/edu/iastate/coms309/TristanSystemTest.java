package edu.iastate.coms309;

import edu.iastate.coms309.card.Card;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.UUID;

import static io.restassured.RestAssured.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(SpringExtension.class)
public class TristanSystemTest {

    @LocalServerPort
    int port;

    private Long testAccountId1;
    private Long testAccountId2;
    private Long testCardId;
    private Long testCardDeleteId;
    private String uniqueSuffix;
    private static long testDotId;
    private Long testDot;
    private Long  testDisplayCardId;
    private Long testUserCardId;

    @BeforeEach
    public void setUp() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
        uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);

        testAccountId1 = createTestAccount("testUser1_" + uniqueSuffix);
        testAccountId2 = createTestAccount("testUser2_" + uniqueSuffix);
        testDot = createDot();
        testCardId = createTestCard("Test_Card");
        testCardDeleteId = createTestCard("Made_For_Deletion");
        testDisplayCardId = addDisplayToAccount();
        testUserCardId = addUserCardToAccount();

    }

    private Long createTestAccount(String username) {
        Response response = given()
                .contentType("application/json")
                .body(Map.of(
                        "username", username,
                        "email", username + "@test.com",
                        "password", "secure123"))
                .post("/api/accounts");

        // Changed expectation to 200 OK
        assertEquals(200, response.getStatusCode(), "Account creation should return 200 OK");
        Long id = response.jsonPath().getLong("id");
        assertNotNull(id, "Account ID should not be null");
        return id;
    }

    public Long addDisplayToAccount() {
        Response response = given()
                .contentType("application/json")
                .body(Map.of(
                        "accountId", testAccountId1,
                        "cardId", testCardId))
                .post("/api/displaycards");
        assertEquals(200, response.getStatusCode(), "Card creation should return 200 OK");
        Long id = response.jsonPath().getLong("id");
        assertNotNull(id, "Card ID should not be null");
        return id; }

    public Long addUserCardToAccount() {
        Response response = given()
                .contentType("application/json")
                .body(Map.of(
                        "accountId", testAccountId1,
                        "cardId", testCardId))
                .post("/api/usercards");
        assertEquals(200, response.getStatusCode(), "Card creation should return 200 OK");
        Long id = response.jsonPath().getLong("id");
        assertNotNull(id, "Card ID should not be null");
        return id; }

    private Long createDot() {
        // Call createDot and store ID
        Response response = post("/api/dots/46.0/90.0")
                .then()
                .statusCode(200)
                .body("latitude", equalTo(90.0F))
                .body("longitude", equalTo(46.0F))
                .extract().response();

        testDotId = response.jsonPath().getLong("id");
        return testDotId;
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

        // Changed expectation to 200 OK
        assertEquals(200, response.getStatusCode(), "Card creation should return 200 OK");
        Long id = response.jsonPath().getLong("id");
        assertNotNull(id, "Card ID should not be null");
        return id;
    }

    @Test
    public void testAccountLogin() {
        // Should return true with correct password
        get("/api/accounts/" + testAccountId1 + "/secure123")
                .then()
                .statusCode(200)
                .body(equalTo("true"));

        // Should return false with incorrect password
        get("/api/accounts/" + testAccountId1 + "/wrongpass")
                .then()
                .statusCode(200)
                .body(equalTo("false"));
    }

    @Test
    public void testGetAccountByUsername() {
        String username = "testUser1_" + uniqueSuffix;

        get("/api/accounts/username/" + username)
                .then()
                .statusCode(200)
                .body("username", equalTo(username))
                .body("email", equalTo(username + "@test.com"));
    }

    @Test
    public void testAccountDeletion() {
        // Delete account
        delete("/api/accounts/" + testAccountId2)
                .then()
                .statusCode(200);

        // Verify it's gone
        get("/api/accounts/" + testAccountId2)
                .then()
                .statusCode(500); // Assuming your controller throws on not found
    }

    @Test
    public void testDuplicateUsernameFails() {
        Response response = given()
                .contentType("application/json")
                .body(Map.of(
                        "username", "testUser1_" + uniqueSuffix,
                        "email", "dupe_" + uniqueSuffix + "@test.com",
                        "password", "1234"))
                .post("/api/accounts");

        assertNotEquals(200, response.statusCode(), "Duplicate username should not return 200 OK");
    }

    @Test
    public void testUnlockDot() {
        put("/api/dots/" + testDot + "/" + testAccountId1)
                .then()
                .statusCode(200)
                .body("card.dex", greaterThan(0));
    }

    @Test
    public void testDotExistence() {
        get("/api/dots/" + testDotId)
                .then()
                .statusCode(200);
        get("/api/dots")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
        get("/api/dots/" + testDotId + "/card")
                .then()
                .statusCode(200);
        delete("/api/dots/" + testDotId)
                .then()
                .statusCode(200);

        get("/api/dots/" + testDotId)
                .then()
                .statusCode(500); // RuntimeException for not found
    }


    @Test
    public void testUpdateCard() {
        // Get by ID
        get("/api/cards/" + testCardId)
                .then()
                .statusCode(200)
                .body("name", equalTo("Test_Card"));

        // Update it
        Card updated = new Card();
        updated.setName("Updated Card");
        updated.setDex(999);
        updated.setHealth(120);
        updated.setRarity('U');

        given()
                .contentType("application/json")
                .body(updated)
                .put("/api/cards/" + testCardId)
                .then()
                .statusCode(200)
                .body("name", equalTo("Updated Card"))
                .body("health", equalTo(120));
    }

    @Test
    public void testSearchAndSorted() {
        // Search
        get("/api/cards/search?name=Python&order=asc")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));

        // Sorted
        get("/api/cards/sorted?order=desc")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    public void testDeleteCard() {
        delete("/api/cards/" + testCardDeleteId)
                .then()
                .statusCode(200);

        get("/api/cards/" + testCardDeleteId)
                .then()
                .statusCode(500); // RuntimeException for not found
    }

    @Test
    public void testCreateCardAndGetAll() {
        Card card = new Card();
        card.setName("Test Card");
        card.setDex(999);
        card.setHealth(100);
        card.setRarity('R');

        Response response = given()
                .contentType("application/json")
                .body(card)
                .post("/api/cards")
                .then()
                .statusCode(200)
                .body("name", equalTo("Test Card"))
                .extract().response();


        get("/api/cards")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
    }

    @Test
    public void testDisplayToAccount() {
        get("/api/displaycards/account/" + testAccountId1)
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
        delete("/api/displaycards/" + testDisplayCardId)
                .then()
                .statusCode(200);

        get("/api/displaycards/" + testDisplayCardId)
                .then()
                .statusCode(500); // RuntimeException for not found
    }

    @Test
    public void testUserCardToAccount() {
        get("/api/usercards/account/" + testAccountId1)
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
        get("/api/usercards/" + testUserCardId)
                .then()
                .statusCode(200);
        delete("/api/usercards/" + testUserCardId)
                .then()
                .statusCode(200);

        get("/api/usercards/" + testUserCardId)
                .then()
                .statusCode(500); // RuntimeException for not found
    }

    @Test
    public void testUserCardStatus() {
        put("/api/usercards/shiny/" + testUserCardId)
                .then()
                .statusCode(200)
                .body("shiny", equalTo(true));
        put("/api/usercards/premium/" + testUserCardId)
                .then()
                .statusCode(200)
                .body("premium", equalTo(true));
    }

    @Test
    public void testUnfriending(){
        post("/api/friends/" + testAccountId1 + "/" + testAccountId2)
                .then()
                .statusCode(200);
        get("/api/friends/" + testAccountId1)
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
        delete("/api/friends/" + testAccountId1 + "/" + testAccountId2)
                .then()
                .statusCode(200);
        get("/api/friends/" + testAccountId1 + "/" + testAccountId2)
                .then()
                .statusCode(200)
                .body(equalTo("false"));
        post("api/friends/outgoingRequests/" + testAccountId1 + "/" + testAccountId2)
                .then()
                .statusCode(200);
        delete("/api/friends/outgoingRequests/" + testAccountId1 + "/" + testAccountId2)
                .then()
                .statusCode(200);
        post("api/friends/outgoingRequests/" + testAccountId1 + "/" + testAccountId2)
                .then()
                .statusCode(200);
        delete("/api/friends/incomingRequests/" + testAccountId2 + "/" + testAccountId1)
                .then()
                .statusCode(200);
        post("api/friends/outgoingRequests/" + testAccountId1 + "/" + testAccountId2)
                .then()
                .statusCode(200);
        delete("/api/friends/outgoingRequests/" + testAccountId1)
                .then()
                .statusCode(200);
        post("api/friends/outgoingRequests/" + testAccountId1 + "/" + testAccountId2)
                .then()
                .statusCode(200);
        delete("/api/friends/incomingRequests/" + testAccountId2)
                .then()
                .statusCode(200);
    }




    }


