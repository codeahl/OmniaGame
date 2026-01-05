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
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;

import java.io.IOException;

@RunWith(AndroidJUnit4.class)
public class TradeActivityTest {

    private static final int TEST_USER_ID = 1;
    private static final String TEST_USERNAME = "testUser";
    private static final String TEST_FRIEND_USERNAME = "testFriend";
    private ActivityScenario<TradeActivity> scenario;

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

        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), TradeActivity.class);
        intent.putExtra("USER_ID", TEST_USER_ID);
        intent.putExtra("USERNAME", TEST_USERNAME);
        intent.putExtra("THEIR_USERNAME", TEST_FRIEND_USERNAME);
        scenario = ActivityScenario.launch(intent);
    }

    @Test
    public void testInitialState() {
        // Verify all UI elements are present
        onView(withId(R.id.card_recycler_view)).check(matches(isDisplayed()));
        onView(withId(R.id.id_input_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.get_button)).check(matches(isDisplayed()));
        onView(withId(R.id.openTradeOfferDialog)).check(matches(isDisplayed()));
        onView(withId(R.id.acceptOrDeclineButton)).check(matches(isDisplayed()));
        onView(withId(R.id.offerBackButton)).check(matches(isDisplayed()));
        onView(withId(R.id.backButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testCreateTradeRequest() {
        // Click to open trade offer dialog
        onView(withId(R.id.openTradeOfferDialog)).perform(click());
        
        // Verify dialog elements
        onView(withId(R.id.cardIdInput)).check(matches(isDisplayed()));
        onView(withId(R.id.sendTradeOfferButton)).check(matches(isDisplayed()));
        onView(withId(R.id.cancelButton)).check(matches(isDisplayed()));
        
        // Test empty input validation
        onView(withId(R.id.sendTradeOfferButton)).perform(click());
        onView(withId(R.id.cardIdInput)).check(matches(hasErrorText("Please enter a card ID")));
        
        // Test invalid input (non-numeric)
        onView(withId(R.id.cardIdInput)).perform(typeText("abc"));
        onView(withId(R.id.sendTradeOfferButton)).perform(click());
        onView(withId(R.id.cardIdInput)).check(matches(hasErrorText("Card ID must be a number")));
        
        // Test valid input
        onView(withId(R.id.cardIdInput)).perform(typeText("1"));
        onView(withId(R.id.sendTradeOfferButton)).perform(click());
        
        // Wait for network request
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    @Test
    public void offerShiny() {
        // Open trade offer dialog
        onView(withId(R.id.openTradeOfferDialog)).perform(click());

        // Check if dialog is shown
        onView(withId(R.id.cardIdInput)).check(matches(isDisplayed()));
        onView(withId(R.id.sendTradeOfferButton)).check(matches(isDisplayed()));
        onView(withId(R.id.cancelButton)).check(matches(isDisplayed()));

        // Input valid shiny card ID
        onView(withId(R.id.cardIdInput)).perform(typeText("64"));


        // Submit the trade offer
        onView(withId(R.id.sendTradeOfferButton)).perform(click());

        // Wait for possible network delay
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


    @Test
    public void testViewPendingTrades() {
        // Click get button to view pending trades
        onView(withId(R.id.get_button)).perform(click());
        
        // Verify pending trades dialog elements
        onView(withId(R.id.tradeResultText)).check(matches(isDisplayed()));
        
        // Wait for network request
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testHandleTrade() {
        // Click accept/decline button
        onView(withId(R.id.acceptOrDeclineButton)).perform(click());
        
        // Verify trade handling dialog elements
        onView(withId(R.id.tradeIdInput)).check(matches(isDisplayed()));
        onView(withId(R.id.acceptTradeButton)).check(matches(isDisplayed()));
        onView(withId(R.id.rejectTradeButton)).check(matches(isDisplayed()));
        onView(withId(R.id.cancelButton)).check(matches(isDisplayed()));
        
        // Test empty input validation
        onView(withId(R.id.acceptTradeButton)).perform(click());
        onView(withId(R.id.tradeIdInput)).check(matches(isDisplayed())); // Dialog should still be visible
        
        // Test accepting trade
        onView(withId(R.id.tradeIdInput)).perform(typeText("1"));
        onView(withId(R.id.acceptTradeButton)).perform(click());
        
        // Wait for network request
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // Test rejecting trade
//        onView(withId(R.id.acceptOrDeclineButton)).perform(click());
//        onView(withId(R.id.tradeIdInput)).perform(typeText("1"));
//        onView(withId(R.id.rejectTradeButton)).perform(click());
        
        // Wait for network request
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testOfferCardBack() {
        // Click offer back button
        onView(withId(R.id.offerBackButton)).perform(click());
        
        // Verify offer card dialog elements
        onView(withId(R.id.inputTradeId)).check(matches(isDisplayed()));
        onView(withId(R.id.inputCardId)).check(matches(isDisplayed()));
        onView(withId(R.id.checkboxShiny)).check(matches(isDisplayed()));
        onView(withId(R.id.checkboxPremium)).check(matches(isDisplayed()));
        onView(withId(R.id.btnOfferCard)).check(matches(isDisplayed()));
        onView(withId(R.id.btnCancel)).check(matches(isDisplayed()));
        
        // Test empty input validation
        onView(withId(R.id.btnOfferCard)).perform(click());
        onView(withId(R.id.inputTradeId)).check(matches(isDisplayed())); // Dialog should still be visible
        
        // Test valid input with shiny and premium
        onView(withId(R.id.inputTradeId)).perform(typeText("1"));
        onView(withId(R.id.inputCardId)).perform(typeText("1"));
        onView(withId(R.id.checkboxShiny)).perform(click());
        onView(withId(R.id.checkboxPremium)).perform(click());
        onView(withId(R.id.btnOfferCard)).perform(click());
        
        // Wait for network request
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testBackButton() {
        // Click back button
        onView(withId(R.id.backButton)).perform(click());
        
        // Activity should finish
        scenario.onActivity(activity -> {
            assert activity.isFinishing();
        });
    }
} 