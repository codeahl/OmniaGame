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
public class JacobSystemTest {
    private static final int SIMULATED_DELAY_MS = 5000;
    @Rule
    public ActivityScenarioRule<MainActivity> activityScenarioRule = new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void goToProfile() {
        String testUsername = "jacob";
        String testPassword = "asdf1234";

        // Create an intent for HomeActivity
        Intent homeIntent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), HomeActivity.class);
        homeIntent.putExtra("USER_ID", 48);
        homeIntent.putExtra("USERNAME", testUsername);

        // Launch HomeActivity
        ActivityScenario<HomeActivity> homeScenario = ActivityScenario.launch(homeIntent);

        // Navigate to cards tab
        homeScenario.onActivity(activity -> {
            BottomNavigationView bottomNav = activity.findViewById(R.id.bottom_navigation);
            bottomNav.setSelectedItemId(R.id.nav_profile);
            try {
                Thread.sleep(SIMULATED_DELAY_MS);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            activity.finish();
        });
    }
}
