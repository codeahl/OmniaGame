package com.example.frontend;

import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class FriendsAdapterTest {
    private Context context;
    private FriendsAdapter adapter;
    private List<Friend> testFriends;
    private RecyclerView recyclerView;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        testFriends = new ArrayList<>();
        
        // Add test friends
        testFriends.add(new Friend("Friend1", 1));
        testFriends.add(new Friend("Friend2", 2));
        
        // Set up RecyclerView with LayoutManager
        recyclerView = new RecyclerView(context);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        
        adapter = new FriendsAdapter(testFriends, null);
        recyclerView.setAdapter(adapter);
    }

    private void runOnMainThread(Runnable runnable) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            runnable.run();
            latch.countDown();
        });
        latch.await(5, TimeUnit.SECONDS);
    }

    @Test
    public void testGetItemCount() throws InterruptedException {
        runOnMainThread(() -> {
            assertEquals("Adapter should have 2 items", 2, adapter.getItemCount());
        });
    }

    @Test
    public void testOnBindViewHolder() throws InterruptedException {
        runOnMainThread(() -> {
            FriendsAdapter.FriendViewHolder holder = adapter.onCreateViewHolder(recyclerView, 0);
            adapter.onBindViewHolder(holder, 0);
            
            TextView usernameView = holder.itemView.findViewById(R.id.usernameTextView);
            assertEquals("Friend1", usernameView.getText().toString());
        });
    }

    @Test
    public void testUpdateFriends() throws InterruptedException {
        runOnMainThread(() -> {
            List<Friend> newFriends = new ArrayList<>();
            newFriends.add(new Friend("New Friend", 3));
            
            adapter.updateFriends(newFriends);
            
            assertEquals("Adapter should have 1 item after update", 1, adapter.getItemCount());
            assertEquals("New Friend", adapter.getFriends().get(0).getUsername());
        });
    }

    @Test
    public void testGetFriends() throws InterruptedException {
        runOnMainThread(() -> {
            List<Friend> friends = adapter.getFriends();
            assertNotNull("Friends list should not be null", friends);
            assertEquals("Should have 2 friends", 2, friends.size());
            assertEquals("First friend should be Friend1", "Friend1", friends.get(0).getUsername());
        });
    }
} 