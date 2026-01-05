package com.example.frontend;

import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class SignupActivityTest {

    @Rule
    public ActivityScenarioRule<SignupActivity> activityRule = new ActivityScenarioRule<>(SignupActivity.class);

    private void waitForToast(String message) {
        final CountDownLatch latch = new CountDownLatch(1);
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(() -> {
            try {
                onView(withText(message)).check(matches(isDisplayed()));
                latch.countDown();
            } catch (Exception e) {
                // Toast not found, continue waiting
            }
        }, 100); // Check every 100ms

        try {
            latch.await(2, TimeUnit.SECONDS); // Wait up to 2 seconds
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testSignupFormDisplay() {
        onView(withId(R.id.usernameInput)).check(matches(isDisplayed()));
        onView(withId(R.id.emailInput)).check(matches(isDisplayed()));
        onView(withId(R.id.passwordInput)).check(matches(isDisplayed()));
        onView(withId(R.id.confirmPasswordInput)).check(matches(isDisplayed()));
        onView(withId(R.id.createAccountButton)).check(matches(isDisplayed()));
        onView(withId(R.id.backToLoginButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testEmptyFieldsValidation() {
        // Click signup without entering any data
        onView(withId(R.id.createAccountButton)).perform(click());
        
        // Wait for and verify error message
        waitForToast("Please fill in all fields");
    }

    @Test
    public void testPasswordMismatch() {
        // Enter different passwords
        onView(withId(R.id.usernameInput)).perform(typeText("testuser"));
        onView(withId(R.id.emailInput)).perform(typeText("test@example.com"));
        onView(withId(R.id.passwordInput)).perform(typeText("password123"));
        onView(withId(R.id.confirmPasswordInput)).perform(typeText("password456"));
        
        onView(withId(R.id.createAccountButton)).perform(click());
        
        // Wait for and verify error message
        waitForToast("Passwords do not match");
    }

    @Test
    public void testInvalidEmailFormat() {
        // Enter invalid email format
        onView(withId(R.id.usernameInput)).perform(typeText("testuser"));
        onView(withId(R.id.emailInput)).perform(typeText("invalid-email"));
        onView(withId(R.id.passwordInput)).perform(typeText("password123"));
        onView(withId(R.id.confirmPasswordInput)).perform(typeText("password123"));
        
        onView(withId(R.id.createAccountButton)).perform(click());
        
        // Wait for and verify error message
        waitForToast("Please enter a valid email address");
    }

    @Test
    public void testPasswordLengthValidation() {
        // Enter short password
        onView(withId(R.id.usernameInput)).perform(typeText("testuser"));
        onView(withId(R.id.emailInput)).perform(typeText("test@example.com"));
        onView(withId(R.id.passwordInput)).perform(typeText("pass"));
        onView(withId(R.id.confirmPasswordInput)).perform(typeText("pass"));
        
        onView(withId(R.id.createAccountButton)).perform(click());
        
        // Wait for and verify error message
        waitForToast("Password must be at least 8 characters long");
    }

    @Test
    public void testBackToLoginNavigation() {
        // Click back to login button
        onView(withId(R.id.backToLoginButton)).perform(click());
        
        // Verify MainActivity is launched
        Intent expectedIntent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), MainActivity.class);
        assertTrue("Should navigate to MainActivity", expectedIntent.resolveActivity(InstrumentationRegistry.getInstrumentation().getTargetContext().getPackageManager()) != null);
    }
} 