package com.example.frontend;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class CardCollectionActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CardAdapter cardAdapter;
    private TextView emptyView;
    private RequestQueue requestQueue;
    private List<Card> cards = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_card_collection);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerView);
        emptyView = findViewById(R.id.emptyView);
        requestQueue = Volley.newRequestQueue(this);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        cardAdapter = new CardAdapter(this, card -> {
            // Handle card click here if needed
            // For now, we'll just show a toast
            Toast.makeText(this, "Card clicked: " + card.getName(), Toast.LENGTH_SHORT).show();
        });
        recyclerView.setAdapter(cardAdapter);

        // Load cards
        loadCards();
    }

    private void loadCards() {
        String url = "http://10.0.2.2:8080/api/cards";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray cardsArray = response.getJSONArray("cards");
                        List<Card> newCards = new ArrayList<>();
                        for (int i = 0; i < cardsArray.length(); i++) {
                            JSONObject cardObject = cardsArray.getJSONObject(i);
                            Card card = new Card(
                                    cardObject.getInt("id"),
                                    cardObject.getString("name"),
                                    cardObject.getInt("health"),
                                    cardObject.getString("rarity").charAt(0),
                                    cardObject.getInt("dex")
                            );
                            newCards.add(card);
                        }
                        cards = newCards;
                        cardAdapter.updateCards(cards);
                        updateEmptyView();
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing card data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Error loading cards", Toast.LENGTH_SHORT).show();
                });

        requestQueue.add(request);
    }

    private void updateEmptyView() {
        if (cards.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.card_collection_menu, menu);
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                cardAdapter.filter(newText);
                return true;
            }
        });
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_sort) {
            cardAdapter.sortByDex();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
} 