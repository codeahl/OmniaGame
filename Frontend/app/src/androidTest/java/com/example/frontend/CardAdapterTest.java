package com.example.frontend;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class CardAdapterTest {
    private Context context;
    private CardAdapter adapter;
    private List<Card> testCards;
    private RecyclerView recyclerView;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        testCards = new ArrayList<>();
        
        // Add test cards
        testCards.add(new Card(1, "Test Card 1", 100, 'R', 50));
        testCards.add(new Card(2, "Test Card 2", 200, 'C', 60));
        
        // Set up RecyclerView with LayoutManager
        recyclerView = new RecyclerView(context);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        
        adapter = new CardAdapter(context, card -> {}); // Empty click listener
        recyclerView.setAdapter(adapter);
        adapter.updateCards(testCards);
    }

    @Test
    public void testGetItemCount() {
        assertEquals("Adapter should have 2 items", 2, adapter.getItemCount());
    }

    @Test
    public void testOnBindViewHolder() {
        CardAdapter.CardViewHolder holder = adapter.onCreateViewHolder(recyclerView, 0);
        
        // Bind the first card
        adapter.onBindViewHolder(holder, 0);
        
        // Verify the card data is displayed correctly
        TextView nameView = holder.itemView.findViewById(R.id.cardName);
        TextView healthView = holder.itemView.findViewById(R.id.cardHealth);
        TextView dexView = holder.itemView.findViewById(R.id.cardDex);
        TextView rarityView = holder.itemView.findViewById(R.id.cardRarity);
        
        assertEquals("Test Card 1", nameView.getText().toString());
        assertEquals("Health: 100", healthView.getText().toString());
        assertEquals("Dex: 50", dexView.getText().toString());
        assertEquals("Rarity: R", rarityView.getText().toString());
    }

    @Test
    public void testUpdateCards() {
        List<Card> newCards = new ArrayList<>();
        newCards.add(new Card(3, "New Card", 300, 'E', 70));
        
        adapter.updateCards(newCards);
        
        assertEquals("Adapter should have 1 item after update", 1, adapter.getItemCount());
    }

    @Test
    public void testFilter() {
        adapter.filter("Test Card 1");
        assertEquals("Should find one matching card", 1, adapter.getItemCount());
        
        adapter.filter("Nonexistent");
        assertEquals("Should find no matching cards", 0, adapter.getItemCount());
    }

    @Test
    public void testSortByDex() {
        adapter.sortByDex();
        // Verify cards are sorted by dex number
        CardAdapter.CardViewHolder holder = adapter.onCreateViewHolder(recyclerView, 0);
        adapter.onBindViewHolder(holder, 0);
        TextView dexView = holder.itemView.findViewById(R.id.cardDex);
        assertEquals("Dex: 50", dexView.getText().toString());
    }
} 