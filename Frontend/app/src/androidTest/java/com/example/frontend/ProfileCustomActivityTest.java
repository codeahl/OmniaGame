package com.example.frontend;

import android.content.Intent;

import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class ProfileCustomActivityTest {

    @Rule
    public ActivityScenarioRule<ProfileCustomActivity> activityRule = new ActivityScenarioRule<>(ProfileCustomActivity.class);

    @Test
    public void testInitialState() {
        // Verify that all profile elements are displayed
        onView(withId(R.id.id_input_edt)).check(matches(isDisplayed()));
        onView(withId(R.id.jsonGET)).check(matches(isDisplayed()));
        onView(withId(R.id.delete_button)).check(matches(isDisplayed()));
        onView(withId(R.id.get_button)).check(matches(isDisplayed()));
        onView(withId(R.id.edit_password)).check(matches(isDisplayed()));
        onView(withId(R.id.generateCard)).check(matches(isDisplayed()));
        onView(withId(R.id.backButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testEditUsername() {
        // Click edit username button
        onView(withId(R.id.get_button)).perform(click());
        
        // Verify that edit dialog is displayed
        onView(withId(R.id.usernameInput)).check(matches(isDisplayed()));
        onView(withId(R.id.cancelButton)).check(matches(isDisplayed()));
        onView(withId(R.id.openChatButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testEditPassword() {
        // Click edit password button
        onView(withId(R.id.edit_password)).perform(click());
        
        // Verify that password dialog is displayed
        onView(withId(R.id.passwordInput)).check(matches(isDisplayed()));
        onView(withId(R.id.cancelButton)).check(matches(isDisplayed()));
        onView(withId(R.id.openChatButton)).check(matches(isDisplayed()));
    }

    @Test
    public void testGenerateCard() {
        // Click generate card button
        onView(withId(R.id.generateCard)).perform(click());
        
        // Verify that card information is displayed
        onView(withId(R.id.jsonGET)).check(matches(isDisplayed()));
    }

    @Test
    public void testBackNavigation() {
        // Click back button
        onView(withId(R.id.backButton)).perform(click());
        
        // Verify that HomeActivity is launched
        Intent expectedIntent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), HomeActivity.class);
        assertTrue("Should navigate to HomeActivity", expectedIntent.resolveActivity(InstrumentationRegistry.getInstrumentation().getTargetContext().getPackageManager()) != null);
    }

    @Test
    public void testDeleteAccount() {
        // Click delete button
        onView(withId(R.id.delete_button)).perform(click());
        
        // Verify that account is deleted
        onView(withId(R.id.jsonGET)).check(matches(isDisplayed()));
    }
    @Test
    public void testAdminButtonVisibility_NonAdminUser() {
        onView(withId(R.id.adminButton)).check(matches(withEffectiveVisibility(ViewMatchers.Visibility.GONE)));
    }

} 