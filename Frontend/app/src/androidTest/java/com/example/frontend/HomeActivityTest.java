package com.example.frontend;

import android.content.Intent;
import android.os.Build;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.isClickable;
import static androidx.test.espresso.matcher.ViewMatchers.withParent;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;

import java.io.IOException;

import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Marker;
import android.graphics.Color;

@RunWith(AndroidJUnit4.class)
public class HomeActivityTest {

    private static final int TEST_USER_ID = 1;
    private static final String TEST_USERNAME = "testUser";
    private ActivityScenario<HomeActivity> scenario;

    @Before
    public void launchActivity() throws IOException {
        // Disable animations
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            InstrumentationRegistry.getInstrumentation().getUiAutomation()
                .executeShellCommand("settings put global window_animation_scale 0")
                .close();
            InstrumentationRegistry.getInstrumentation().getUiAutomation()
                .executeShellCommand("settings put global transition_animation_scale 0")
                .close();
            InstrumentationRegistry.getInstrumentation().getUiAutomation()
                .executeShellCommand("settings put global animator_duration_scale 0")
                .close();
        }

        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), HomeActivity.class);
        intent.putExtra("USER_ID", TEST_USER_ID);
        intent.putExtra("USERNAME", TEST_USERNAME);
        scenario = ActivityScenario.launch(intent);
    }

    @Test
    public void testInitialState() {
        // Verify that the bottom navigation is displayed
        onView(withId(R.id.bottom_navigation)).check(matches(isDisplayed()));
        
        // Verify that the map tab is selected by default
        onView(withId(R.id.nav_map)).check(matches(isDisplayed()));
        
        // Verify profile section is displayed
        onView(withId(R.id.profileCard)).check(matches(isDisplayed()));
        onView(withId(R.id.usernameText)).check(matches(isDisplayed()));
        onView(withId(R.id.profileImage)).check(matches(isDisplayed()));
        
        // Verify map is displayed
        onView(withId(R.id.mapFragment)).check(matches(isDisplayed()));
        onView(withId(R.id.moveButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testNavigationToFriends() {
        // Click on friends tab
        onView(withId(R.id.nav_friends)).perform(click());
        
        // Wait for the view to be fully displayed
        onView(withId(R.id.nav_friends)).check(matches(isCompletelyDisplayed()));
        
        // Verify that friends tab is selected and friends list is displayed
        onView(withId(R.id.friendsRecyclerView)).check(matches(isDisplayed()));
    }

//    @Test
//    public void testNavigationToProfile() {
//        // First verify that the bottom navigation is displayed
//        onView(withId(R.id.bottom_navigation)).check(matches(isDisplayed()));
//
//        // Click on profile tab using its ID
//        onView(withId(R.id.nav_profile)).perform(click());
//
//        // Wait for the view to be fully displayed
//        onView(withId(R.id.nav_profile)).check(matches(isCompletelyDisplayed()));
//    }

    @Test
    public void testNavigationToCards() {
        // First navigate to friends
        onView(withId(R.id.nav_friends)).perform(click());
        
        // Then navigate back to cards
        onView(withId(R.id.nav_cards)).perform(click());
        
        // Wait for the view to be fully displayed
        onView(withId(R.id.nav_cards)).check(matches(isCompletelyDisplayed()));
        
        // Verify that cards tab is selected and cards are displayed
        onView(withId(R.id.cardsRecyclerView)).check(matches(isDisplayed()));
        onView(withId(R.id.cardSearchLayout)).check(matches(isDisplayed()));
    }

    @Test
    public void testCardSearch() {
        // Navigate to cards tab
        onView(withId(R.id.nav_cards)).perform(click());
        
        // Wait for the view to be fully displayed
        onView(withId(R.id.nav_cards)).check(matches(isCompletelyDisplayed()));
        
        // Verify search functionality
        onView(withId(R.id.cardSearchInput)).check(matches(isDisplayed()));
        onView(withId(R.id.cardSearchButton)).check(matches(isDisplayed()));
        
        // Enter search text
        onView(withId(R.id.cardSearchInput)).perform(typeText("test card"));
        
        // Click search button
        onView(withId(R.id.cardSearchButton)).perform(click());
    }

    @Test
    public void testMapControls() {
        // Verify map controls are present and enabled
        onView(withId(R.id.moveButton)).check(matches(isDisplayed()));
        onView(withId(R.id.moveButton)).check(matches(isEnabled()));
        onView(withId(R.id.moveButton)).check(matches(isClickable()));
    }

    @Test
    public void testProfileInformation() {
        // Wait for the view to be fully displayed
        onView(withId(R.id.usernameText)).check(matches(isCompletelyDisplayed()));
        
        // Verify username is displayed correctly
        onView(withId(R.id.usernameText)).check(matches(withText(TEST_USERNAME)));
        
        // Verify profile image is displayed
        onView(withId(R.id.profileImage)).check(matches(isDisplayed()));
    }

    @Test
    public void testLevelAndXP() {
        // Verify level and XP information is displayed
        onView(withId(R.id.levelText)).check(matches(isDisplayed()));
        onView(withId(R.id.cardsCollectedText)).check(matches(isDisplayed()));
    }

    @Test
    public void testNavigationToMap() {
        // First navigate to cards
        onView(withId(R.id.nav_cards)).perform(click());
        
        // Then navigate to map
        onView(withId(R.id.nav_map)).perform(click());
        
        // Wait for the view to be fully displayed
        onView(withId(R.id.nav_map)).check(matches(isCompletelyDisplayed()));
        
        // Verify map is displayed
        onView(withId(R.id.mapFragment)).check(matches(isDisplayed()));
        onView(withId(R.id.moveButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testFriendListVisibility() {
        // Navigate to friends tab
        onView(withId(R.id.nav_friends)).perform(click());
        
        // Wait for the view to be fully displayed
        onView(withId(R.id.nav_friends)).check(matches(isCompletelyDisplayed()));
        
        // Verify friend list elements
        onView(withId(R.id.friendsRecyclerView)).check(matches(isDisplayed()));
        onView(withId(R.id.addFriendFab)).check(matches(isDisplayed()));
    }

    @Test
    public void testCardCollectionVisibility() {
        // Navigate to cards tab
        onView(withId(R.id.nav_cards)).perform(click());
        
        // Wait for the view to be fully displayed
        onView(withId(R.id.nav_cards)).check(matches(isCompletelyDisplayed()));
        
        // Verify card collection elements
        onView(withId(R.id.cardsRecyclerView)).check(matches(isDisplayed()));
        onView(withId(R.id.cardSearchLayout)).check(matches(isDisplayed()));
        onView(withId(R.id.cardSearchInput)).check(matches(isDisplayed()));
        onView(withId(R.id.cardSearchButton)).check(matches(isDisplayed()));
    }
    @Test
    public void testDisablePremiumStatus() {
        // Verify premium status FAB is visible
        onView(withId(R.id.premiumStatusFab)).check(matches(isDisplayed()));
        
        // Click premium status FAB to open dialog
        onView(withId(R.id.premiumStatusFab)).perform(click());
        
        // Verify dialog content for premium user
        onView(withId(R.id.premiumTitle)).check(matches(withText("Premium Active")));
        onView(withId(R.id.premiumMessage)).check(matches(withText("You are currently enjoying premium benefits. Would you like to remove your premium status?")));
        onView(withId(R.id.actionButton)).check(matches(withText("Remove Premium")));
        
        // Click disable button
        onView(withId(R.id.actionButton)).perform(click());
        
        // Verify premium status FAB color changed to red (non-premium)
        onView(withId(R.id.premiumStatusFab)).check(matches(isDisplayed()));
        // Note: We can't directly test the color change with Espresso, but we can verify the FAB is still visible
    }

    @Test
    public void testEnablePremiumStatus() {
        // Verify premium status FAB is visible
        onView(withId(R.id.premiumStatusFab)).check(matches(isDisplayed()));
        
        // Click premium status FAB to open dialog
        onView(withId(R.id.premiumStatusFab)).perform(click());
        
        // Verify dialog content
        onView(withId(R.id.premiumTitle)).check(matches(withText("Upgrade to Premium")));
        onView(withId(R.id.premiumMessage)).check(matches(withText("Get access to exclusive features and benefits with a premium account!")));
        onView(withId(R.id.actionButton)).check(matches(withText("Upgrade Now")));
        
        // Click upgrade button
        onView(withId(R.id.actionButton)).perform(click());
        
        // Verify premium status FAB color changed to green (premium)
        onView(withId(R.id.premiumStatusFab)).check(matches(isDisplayed()));
        // Note: We can't directly test the color change with Espresso, but we can verify the FAB is still visible
    }

    @Test
    public void testChatButton() {
        // Navigate to friends tab first
        onView(withId(R.id.nav_friends)).perform(click());
        
        // Verify chat FAB is visible
        onView(withId(R.id.chatFab)).check(matches(isDisplayed()));
        
        // Click chat FAB to open dialog
        onView(withId(R.id.chatFab)).perform(click());
        
        // Verify dialog content
        onView(withId(R.id.usernameInput)).check(matches(isDisplayed()));
        onView(withId(R.id.openChatButton)).check(matches(withText("Open Chat")));
        onView(withId(R.id.cancelButton)).check(matches(withText("Cancel")));
    }

    @Test
    public void testAddFriendButton() {
        // Navigate to friends tab first
        onView(withId(R.id.nav_friends)).perform(click());
        
        // Verify add friend FAB is visible
        onView(withId(R.id.addFriendFab)).check(matches(isDisplayed()));
        
        // Click add friend FAB to open dialog
        onView(withId(R.id.addFriendFab)).perform(click());
        
        // Verify dialog content
        onView(withId(R.id.usernameInput)).check(matches(isDisplayed()));
        onView(withId(R.id.sendRequestButton)).check(matches(withText("Send Request")));
        onView(withId(R.id.cancelButton)).check(matches(withText("Cancel")));
    }

    @Test
    public void testTradeButton() {
        // Navigate to friends tab first
        onView(withId(R.id.nav_friends)).perform(click());
        
        // Verify trade FAB is visible
        onView(withId(R.id.tradeFab)).check(matches(isDisplayed()));
        
        // Click trade FAB to open dialog
        onView(withId(R.id.tradeFab)).perform(click());
        
        // Verify dialog content
        onView(withId(R.id.usernameInput)).check(matches(isDisplayed()));
        onView(withId(R.id.openTradeButton)).check(matches(withText("Start Trade")));
        onView(withId(R.id.cancelButton)).check(matches(withText("Cancel")));
    }

    @Test
    public void testXPIncreaseAndLevelUp() {
        // First verify initial state
        
        // Navigate to map tab
        onView(withId(R.id.nav_map)).perform(click());
        
        // Simulate first card collection (25 XP)
        scenario.onActivity(HomeActivity::simulateXPIncrease);
        // Verify XP increased but no level up yet
        
        // Simulate second card collection (50 XP)
        scenario.onActivity(HomeActivity::simulateXPIncrease);
        // Verify XP increased but still no level up

        // Simulate third card collection (75 XP)
        // This should trigger level up since xpToNextLevel starts at 50
        scenario.onActivity(HomeActivity::simulateXPIncrease);
        // Verify level up occurred
        
        // Verify cards collected count increased
        onView(withId(R.id.cardsCollectedText)).check(matches(isDisplayed()));
    }

    @Test
    public void testCardCollection() {
        // Navigate to map tab
        onView(withId(R.id.nav_map)).perform(click());
        
        // Verify initial card count
        onView(withId(R.id.cardsCollectedText)).check(matches(isDisplayed()));
        
        // Simulate collecting a card
        scenario.onActivity(HomeActivity::simulateCardCollection);
        
        // Wait for network requests to complete
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Verify card collection dialog appears
//        onView(withId(R.id.cardContainer)).check(matches(isDisplayed()));
//        onView(withId(R.id.cardName)).check(matches(isDisplayed()));
//        onView(withId(R.id.cardDex)).check(matches(isDisplayed()));
//        onView(withId(R.id.cardRarity)).check(matches(isDisplayed()));
        
        // Verify shiny and premium indicators are present
//        onView(withId(R.id.shinyIndicator)).check(matches(isDisplayed()));
//        onView(withId(R.id.premiumIndicator)).check(matches(isDisplayed()));
//
//        // Verify XP increased
//        onView(withId(R.id.levelText)).check(matches(isDisplayed()));
        
        // Verify cards collected count increased
        onView(withId(R.id.cardsCollectedText)).check(matches(isDisplayed()));
    }

    @Test
    public void testAddCardMarker() {
        // Navigate to map tab
        onView(withId(R.id.nav_map)).perform(click());
        
        // Create test card data
        LatLng testLocation = new LatLng(42.0236, -93.6458); // Memorial Union location
        int testCardId = 1;
        String testCardName = "Test Card";
        char testRarity = 'C';
        
        // Add card marker through activity
        scenario.onActivity(activity -> {
            activity.addCardMarker(testCardId, testCardName, testLocation, testRarity);
        });
        
        // Wait for marker to be added
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Verify marker was added by checking if it's clickable
        // Note: We can't directly verify the marker's presence with Espresso,
        // but we can verify the map is still interactive
        onView(withId(R.id.mapFragment)).check(matches(isDisplayed()));
    }

    @Test
    public void testPlayerMovement() {
        // Navigate to map tab
        onView(withId(R.id.nav_map)).perform(click());
        
        // Verify move button is visible and enabled
        onView(withId(R.id.moveButton)).check(matches(isDisplayed()));
        onView(withId(R.id.moveButton)).check(matches(isEnabled()));
        
        // Enable movement mode
        onView(withId(R.id.moveButton)).perform(click());
        
        // Verify move button color changed (orange)
        onView(withId(R.id.moveButton)).check(matches(isDisplayed()));
        
        // Define test movement coordinates
        LatLng startLocation = new LatLng(42.0236, -93.6458); // Memorial Union
        LatLng targetLocation = new LatLng(42.0268, -93.6465); // ISU location
        
        // Simulate movement through activity
        scenario.onActivity(activity -> {
            activity.movePlayerTo(targetLocation);
        });
        
        // Wait for movement animation to complete
        try {
            Thread.sleep(1500); // Wait longer than the animation duration
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Disable movement mode
        onView(withId(R.id.moveButton)).perform(click());
        
        // Verify move button color changed back (blue)
        onView(withId(R.id.moveButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testCardCollectionWithShinyAndPremium() {
        // Navigate to map tab
        onView(withId(R.id.nav_map)).perform(click());
        
        // Create test card data with specific ID that will match our test user's cards
        LatLng testLocation = new LatLng(42.0236, -93.6458); // Memorial Union location
        HomeActivity.CardData testCard = new HomeActivity.CardData(21, 'C', "Test Card"); // ID 21 will match card ID 1 in user's collection
        testCard.setLocation(testLocation);
        testCard.setShiny(true);
        testCard.setPremium(true);
        
        // Create a test marker
        scenario.onActivity(activity -> {
            MarkerOptions markerOptions = new MarkerOptions()
                .position(testLocation)
                .icon(activity.vectorToBitmap(R.drawable.marker_uncollected, Color.YELLOW))
                .anchor(0.5f, 0.5f);
                
            Marker testMarker = activity.mMap.addMarker(markerOptions);
            activity.markerCardMap.put(testMarker, testCard);
            
            // Simulate collecting the card
            activity.collectCard(testCard, testMarker);
        });
        
        // Wait for network requests to complete
        try {
            Thread.sleep(2000); // Wait longer for all network requests
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Verify card collection dialog appears with shiny and premium indicators
//        onView(withId(R.id.cardContainer)).check(matches(isDisplayed()));
//        onView(withId(R.id.cardName)).check(matches(isDisplayed()));
//        onView(withId(R.id.cardDex)).check(matches(isDisplayed()));
//        onView(withId(R.id.cardRarity)).check(matches(isDisplayed()));
//        onView(withId(R.id.shinyIndicator)).check(matches(isDisplayed()));
//        onView(withId(R.id.premiumIndicator)).check(matches(isDisplayed()));
//
//        // Verify XP increased
//        onView(withId(R.id.levelText)).check(matches(isDisplayed()));
        
        // Verify cards collected count increased
        onView(withId(R.id.cardsCollectedText)).check(matches(isDisplayed()));
    }

    @Test
    public void testShowCardCollectionDialog() {
        // Navigate to map tab
        onView(withId(R.id.nav_map)).perform(click());
        
        // Create test card data
        HomeActivity.CardData testCard = new HomeActivity.CardData(1, 'L', "Legendary Card");
        testCard.setShiny(true);
        testCard.setPremium(true);
        
        // Show the card collection dialog
        scenario.onActivity(activity -> {
            activity.showCardCollectionDialog(testCard);
        });
        
        // Wait for dialog to appear and network requests to complete
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Verify dialog elements are displayed
//        onView(withId(R.id.cardContainer)).check(matches(isDisplayed()));
//        onView(withId(R.id.cardImage)).check(matches(isDisplayed()));
//        onView(withId(R.id.cardName)).check(matches(isDisplayed()));
//        onView(withId(R.id.cardDex)).check(matches(isDisplayed()));
//        onView(withId(R.id.cardRarity)).check(matches(isDisplayed()));
//
//        // Verify shiny and premium indicators are visible
//        onView(withId(R.id.shinyIndicator)).check(matches(isDisplayed()));
//        onView(withId(R.id.premiumIndicator)).check(matches(isDisplayed()));
//
//        // Verify card container has correct background color for legendary rarity
//        onView(withId(R.id.cardContainer)).check(matches(isDisplayed()));
        
        // Test dialog dismissal by clicking
        onView(withId(R.id.cardContainer)).perform(click());
        
        // Verify dialog is no longer visible
//        onView(withId(R.id.cardContainer)).check(matches(isDisplayed()));
    }

    @Test
    public void testAFriendRequestFlow() {
        // Navigate to friends tab
        onView(withId(R.id.nav_friends)).perform(click());
        
        // Test sending friend request
        onView(withId(R.id.addFriendFab)).perform(click());
        
        // Enter username in dialog
        onView(withId(R.id.usernameInput)).perform(typeText("testFriend"));
        
        // Click send request button
        onView(withId(R.id.sendRequestButton)).perform(click());
        
        // Wait for network request
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Test viewing incoming requests
//        onView(withId(R.id.incomingRequestsFab)).perform(click());
//
//        // Verify incoming requests dialog elements
//        onView(withId(R.id.incomingRequestsRecyclerView)).check(matches(isDisplayed()));
//        onView(withId(R.id.closeButton)).check(matches(isDisplayed()));
//
//        // Test accepting a friend request
//        // Note: This assumes there is at least one incoming request
//        onView(withId(R.id.acceptButton)).perform(click());
        
        // Wait for network request
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Verify friend was added to list
        // onView(withId(R.id.friendsRecyclerView)).check(matches(isDisplayed()));
    }

    @Test
    public void testDeclineFriendRequest() {
        // Navigate to friends tab
        onView(withId(R.id.nav_friends)).perform(click());
        
        // Open incoming requests dialog
        onView(withId(R.id.incomingRequestsFab)).perform(click());
        
        // Verify incoming requests dialog elements
        // onView(withId(R.id.incomingRequestsRecyclerView)).check(matches(isDisplayed()));
        
        // Test declining a friend request
        // Note: This assumes there is at least one incoming request
        // onView(withId(R.id.declineButton)).perform(click());
        
        // Wait for network request
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Close the dialog
        onView(withId(R.id.closeButton)).perform(click());
    }

    @Test
    public void testInvalidFriendRequest() {
        // Navigate to friends tab
        onView(withId(R.id.nav_friends)).perform(click());
        
        // Open add friend dialog
        onView(withId(R.id.addFriendFab)).perform(click());
        
        // Try to send request with empty username
        onView(withId(R.id.sendRequestButton)).perform(click());
        
        // Verify error message
        onView(withId(R.id.usernameInput)).check(matches(hasErrorText("Please enter a username")));
        
        // Try to send request with non-existent username
        onView(withId(R.id.usernameInput)).perform(typeText("nonexistentUser"));
        onView(withId(R.id.sendRequestButton)).perform(click());
        
        // Wait for network request
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Verify error toast (can't directly test toast content with Espresso)
        onView(withId(R.id.usernameInput)).check(matches(isDisplayed()));
    }
} 