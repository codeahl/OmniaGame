package com.example.frontend;

import android.content.Context;
import android.content.Intent;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.core.app.ActivityScenario;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class RyanSystemTest {

    // 2 Second Delay
    private static final int SIMULATED_DELAY_MS = 2000;

    @Rule
    public ActivityScenarioRule<MainActivity> activityScenarioRule = new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void goToCards() {
        String testUsername = "Zoro";
        String testPassword = "pass2";

        // Create an intent for HomeActivity
        Intent homeIntent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), HomeActivity.class);
        homeIntent.putExtra("USER_ID", 48);
        homeIntent.putExtra("USERNAME", testUsername);

        // Launch HomeActivity
        ActivityScenario<HomeActivity> homeScenario = ActivityScenario.launch(homeIntent);
        
        // Navigate to cards tab
        homeScenario.onActivity(activity -> {
            BottomNavigationView bottomNav = activity.findViewById(R.id.bottom_navigation);
            bottomNav.setSelectedItemId(R.id.nav_cards);
            try {
                Thread.sleep(SIMULATED_DELAY_MS);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            activity.finish();
        });
    }

    @Test
    public void goToFriends() {
        String testUsername = "Zoro";
        String testPassword = "pass2";

        // Create an intent for HomeActivity
        Intent homeIntent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), HomeActivity.class);
        homeIntent.putExtra("USER_ID", 48);
        homeIntent.putExtra("USERNAME", testUsername);

        // Launch HomeActivity
        ActivityScenario<HomeActivity> homeScenario = ActivityScenario.launch(homeIntent);

        // Navigate to friends tab
        homeScenario.onActivity(activity -> {
            BottomNavigationView bottomNav = activity.findViewById(R.id.bottom_navigation);
            bottomNav.setSelectedItemId(R.id.nav_friends);
            try {
                Thread.sleep(SIMULATED_DELAY_MS);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            activity.finish();
        });
    }

    @Test
    public void loginAsLuffy() {
        String testUsername = "Luffy";
        String testPassword = "pass1";

        activityScenarioRule.getScenario().onActivity(activity -> {
            activity.usernameInput.setText(testUsername);
            activity.passwordInput.setText(testPassword);
            activity.loginButton.performClick();
            activity.finish();
        });
    }

    @Test
    public void loginAsSanji() {
        String testUsername = "Sanji";
        String testPassword = "pass1";

        activityScenarioRule.getScenario().onActivity(activity -> {
            activity.usernameInput.setText(testUsername);
            activity.passwordInput.setText(testPassword);
            activity.loginButton.performClick();
            activity.finish();
        });
    }
}