package com.example.frontend;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class TradeActivity extends AppCompatActivity {
    /**
     * Adapter for managing the card collection display
     */
    private CardAdapter cardAdapter;
    private TextView usernameAndId;
    private String username;
    private int userId;
    private RecyclerView cardRecyclerView;
    private int friendId;

    public interface FriendIdCallback {
        void onFriendIdFetched(int friendId);

        void onError(String errorMessage);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trade);

        cardRecyclerView = findViewById(R.id.card_recycler_view);
        cardRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        cardAdapter = new CardAdapter(this, card -> Toast.makeText(this, "Card clicked: " + card.getName(), Toast.LENGTH_SHORT).show());
        cardRecyclerView.setAdapter(cardAdapter);

        usernameAndId = findViewById(R.id.id_input_edt);
        Button getButton = findViewById(R.id.get_button);
        Button sendTradeRequestButton = findViewById(R.id.openTradeOfferDialog);
        Button tradeHandleButton = findViewById(R.id.acceptOrDeclineButton);
        Button sendOfferBackButton = findViewById(R.id.offerBackButton);
        MaterialButton backButton = findViewById(R.id.backButton);

        userId = getIntent().getIntExtra("USER_ID", -1);
        username = getIntent().getStringExtra("USERNAME");
        String theirUsername = getIntent().getStringExtra("THEIR_USERNAME");

        fetchFriendId(theirUsername, new FriendIdCallback() {
            @Override
            public void onFriendIdFetched(int id) {
                friendId = id;
                Log.w("userID", String.valueOf(userId));
                Log.w("friendID", String.valueOf(friendId));
                usernameAndId.setText(theirUsername + "'s cards");
                loadCards(friendId);
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(TradeActivity.this, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(TradeActivity.this, HomeActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
            finish();
        });

        sendTradeRequestButton.setOnClickListener(v -> {
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_trade_offer, null);

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            AlertDialog dialog = builder.setView(dialogView).create();

            // Make dialog background semi-transparent
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.getWindow().setDimAmount(0.8f);
            }

            // Get dialog views
            TextInputEditText offeredCardIdInput = dialogView.findViewById(R.id.cardIdInput);
            MaterialButton cancelButton = dialogView.findViewById(R.id.cancelButton);
            MaterialButton sendTradeOfferButton = dialogView.findViewById(R.id.sendTradeOfferButton);
            dialog.show();

            // Set up button clicks
            cancelButton.setOnClickListener(b -> dialog.dismiss());

            sendTradeOfferButton.setOnClickListener(c -> {
                String offeredCardIdString = offeredCardIdInput.getText().toString().trim();

                if (offeredCardIdString.isEmpty()) {
                    offeredCardIdInput.setError("Please enter a card ID");
                    return;
                }
                int offeredCardIdInt;
                try {
                    offeredCardIdInt = Integer.parseInt(offeredCardIdString);
                } catch (NumberFormatException e) {
                    offeredCardIdInput.setError("Card ID must be a number");
                    return;
                }

                getCardAndCreateTrade(userId, friendId, offeredCardIdInt);

            });

        });
        getButton.setOnClickListener(v -> {
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_pending_trades, null);
            TextView tradeResultText = dialogView.findViewById(R.id.tradeResultText);

            String url = "http://coms-3090-045.class.las.iastate.edu:8080/api/trades/pending/" + userId;

            JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, response -> {
                StringBuilder resultBuilder = new StringBuilder();

                for (int i = 0; i < response.length(); i++) {
                    try {
                        JSONObject trade = response.getJSONObject(i);
                        int tradeId = trade.getInt("id");
                        String status = trade.optString("status", "UNKNOWN");

                        // Get user1's card name
                        JSONObject user1CardObj = trade.optJSONObject("user1Card");
                        String user1CardName = "No card";
                        if (user1CardObj != null) {
                            JSONObject card = user1CardObj.optJSONObject("card");
                            if (card != null) {
                                user1CardName = card.optString("name", "Unknown");
                            }
                        }

                        // Get user2's card name
                        JSONObject user2CardObj = trade.optJSONObject("user2Card");
                        String user2CardName = "No card";
                        if (user2CardObj != null) {
                            JSONObject card = user2CardObj.optJSONObject("card");
                            if (card != null) {
                                user2CardName = card.optString("name", "Unknown");
                            }
                        }

                        resultBuilder.append("Trade ID: ").append(tradeId).append("\n").append("User 1 Offered: ").append(user1CardName).append("\n").append("User 2 Offered: ").append(user2CardName).append("\n").append("Status: ").append(status).append("\n\n");

                    } catch (JSONException e) {
                        e.printStackTrace();
                        resultBuilder.append("Error parsing trade data.\n\n");
                    }
                }

                tradeResultText.setText(resultBuilder.toString());
            }, error -> {
                Toast.makeText(getApplicationContext(), "Failed to load trades", Toast.LENGTH_SHORT).show();
                tradeResultText.setText("Error loading trades.");
            });

            Volley.newRequestQueue(getApplicationContext()).add(request);

            new AlertDialog.Builder(TradeActivity.this).setTitle("Pending Trades").setView(dialogView).setPositiveButton("Close", null).show();
        });
        sendOfferBackButton.setOnClickListener(v -> showOfferCardDialog());
        tradeHandleButton.setOnClickListener(v -> {
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_trade_handling, null);
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setView(dialogView);
            AlertDialog dialog = builder.create();
            dialog.show();

            EditText tradeIdInput = dialogView.findViewById(R.id.tradeIdInput);
            Button acceptButton = dialogView.findViewById(R.id.acceptTradeButton);
            Button rejectButton = dialogView.findViewById(R.id.rejectTradeButton);
            Button cancelButton = dialogView.findViewById(R.id.cancelButton);

            acceptButton.setOnClickListener(view -> {
                String tradeId = tradeIdInput.getText().toString().trim();
                if (!tradeId.isEmpty()) {
                    String tradeDetailsUrl = "http://coms-3090-045.class.las.iastate.edu:8080/api/trades/" + tradeId;

                    JsonObjectRequest getTradeRequest = new JsonObjectRequest(Request.Method.GET, tradeDetailsUrl, null, response -> {
                        try {
                            int user1Id = response.getJSONObject("user1").getInt("id");
                            int user2Id = response.getJSONObject("user2").getInt("id");

                            String roleEndpoint = (userId == user1Id) ? "user1" : (userId == user2Id) ? "user2" : null;

                            if (roleEndpoint == null) {
                                Toast.makeText(this, "You're not part of this trade", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            String acceptUrl = "http://coms-3090-045.class.las.iastate.edu:8080/api/trades/" + tradeId + "/" + roleEndpoint + "/accept";

                            StringRequest acceptRequest = new StringRequest(Request.Method.PUT, acceptUrl, r -> Toast.makeText(this, "Accepted trade #" + tradeId, Toast.LENGTH_SHORT).show(), e -> Toast.makeText(this, "Failed to accept trade", Toast.LENGTH_SHORT).show());

                            Volley.newRequestQueue(this).add(acceptRequest);
                            dialog.dismiss();
                        } catch (JSONException e) {
                            Toast.makeText(this, "Error reading trade data", Toast.LENGTH_SHORT).show();
                        }
                    }, error -> Toast.makeText(this, "Failed to fetch trade info", Toast.LENGTH_SHORT).show());

                    Volley.newRequestQueue(this).add(getTradeRequest);
                } else {
                    Toast.makeText(this, "Please enter a Trade ID", Toast.LENGTH_SHORT).show();
                }
            });


            rejectButton.setOnClickListener(view -> {
                String tradeId = tradeIdInput.getText().toString().trim();
                if (!tradeId.isEmpty()) {
                    String url = "http://coms-3090-045.class.las.iastate.edu:8080/api/trades/" + tradeId + "/reject";

                    StringRequest rejectRequest = new StringRequest(Request.Method.PUT, url, response -> Toast.makeText(this, "Rejected trade #" + tradeId, Toast.LENGTH_SHORT).show(), error -> Toast.makeText(this, "Failed to reject trade", Toast.LENGTH_SHORT).show());

                    Volley.newRequestQueue(this).add(rejectRequest);
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Please enter a Trade ID", Toast.LENGTH_SHORT).show();
                }
            });

            cancelButton.setOnClickListener(view -> dialog.dismiss());
        });

    }

    private void loadCards(int fId) {
        String card_url = "http://coms-3090-045.class.las.iastate.edu:8080/api/usercards/account/" + fId;
        Log.d("endpoint", card_url);
        Log.d("friend id in load cards", String.valueOf(fId));
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, card_url, null, response -> {
            List<Card> cards = new ArrayList<>();
            for (int i = 0; i < response.length(); i++) {
                try {
                    JSONObject wrapperObj = response.getJSONObject(i);
                    JSONObject cardObj = wrapperObj.getJSONObject("card");
                    int id = cardObj.getInt("id");
                    String name = cardObj.getString("name");
                    int health = cardObj.getInt("health");
                    char rarity = cardObj.getString("rarity").charAt(0);
                    int dex = cardObj.getInt("dex");
                    cards.add(new Card(id, name, health, rarity, dex));
                } catch (JSONException e) {
                    Log.e("Card Parse Error", "Error parsing card: " + e.getMessage());
                    Toast.makeText(this, "Error parsing card data", Toast.LENGTH_SHORT).show();
                }
            }
            cardAdapter.updateCards(cards);
        }, error -> {
            Log.e("Card Load Error", "Error loading cards: " + error.getMessage());
            Toast.makeText(this, "Error loading cards", Toast.LENGTH_SHORT).show();
        });

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void fetchFriendId(String username, FriendIdCallback callback) {
        String url = "http://coms-3090-045.class.las.iastate.edu:8080/api/accounts/username/" + username;
        Log.d("friend_url endpoint", url);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, response -> {
            try {
                int id = response.getInt("id");
                Log.d("friendID in fetch", String.valueOf(id));
                callback.onFriendIdFetched(id);
            } catch (JSONException e) {
                e.printStackTrace();
                callback.onError("JSON error: " + e.getMessage());
            }
        }, error -> {
            Log.e("fetchFriendId", "Error fetching friend ID", error);
            callback.onError("Network error: " + error.getMessage());
        });

        Volley.newRequestQueue(this).add(request);
    }


    private void createTradeRequest(int user1Id, int user2Id, int user1CardId, boolean user1Premium, boolean user1Shiny) {
        String tradeUrl = "http://coms-3090-045.class.las.iastate.edu:8080/api/trades";

        JSONObject tradeObject = new JSONObject();
        try {
            tradeObject.put("user1Id", user1Id);
            tradeObject.put("user2Id", friendId);
            tradeObject.put("user1CardId", user1CardId);
            tradeObject.put("user1Premium", user1Premium);
            tradeObject.put("user2Shiny", user1Shiny);
        } catch (JSONException e) {
            Log.e("TradeRequest", "JSON Error: " + e.getMessage());
            Toast.makeText(this, "Failed to create trade JSON", Toast.LENGTH_SHORT).show();
            return;
        }
        Log.d("JSON object", tradeObject.toString());

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, tradeUrl, tradeObject, response -> {
            Toast.makeText(this, "Trade request sent successfully!", Toast.LENGTH_SHORT).show();
            Log.d("TradeRequest", "Response: " + response.toString());
        }, error -> {
            Log.e("TradeRequest", "Error: " + error.toString());
            Toast.makeText(this, "Failed to send trade request", Toast.LENGTH_SHORT).show();
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void offerCardAsUser2(int tradeId, int offeredCardId, boolean shiny, boolean premium) {
        String baseUrl = "http://coms-3090-045.class.las.iastate.edu:8080/api/trades/";
        StringBuilder urlBuilder = new StringBuilder(baseUrl).append(tradeId).append("/user2/card/").append(offeredCardId);

        // Append query parameters if shiny/premium are true
        boolean hasQuery = false;
        if (shiny) {
            urlBuilder.append(hasQuery ? "&" : "?").append("shiny=true");
            hasQuery = true;
        }
        if (premium) {
            urlBuilder.append(hasQuery ? "&" : "?").append("premium=true");
        }

        String finalUrl = urlBuilder.toString();
        Log.d("OfferCardUser2", "PUT URL: " + finalUrl);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, finalUrl, null, response -> {
            Toast.makeText(getApplicationContext(), "Card offered successfully!", Toast.LENGTH_SHORT).show();
            Log.d("OfferCardUser2", "Response: " + response.toString());
        }, error -> {
            Log.e("OfferCardUser2", "Error offering card", error);
            Toast.makeText(getApplicationContext(), "Failed to offer card", Toast.LENGTH_SHORT).show();
        });

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void offerCardAsUser2(String tradeId, String offeredCardId, boolean isShiny, boolean isPremium) {
        String url = "http://coms-3090-045.class.las.iastate.edu:8080/api/trades/" + tradeId + "/user2/card/" + offeredCardId + "?shiny=" + isShiny + "&premium=" + isPremium;

        StringRequest putRequest = new StringRequest(Request.Method.PUT, url, response -> Toast.makeText(this, "Card offered successfully for trade #" + tradeId, Toast.LENGTH_SHORT).show(), error -> Toast.makeText(this, "Failed to offer card", Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(putRequest);
    }

    private void showOfferCardDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_user2_offer, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        EditText inputTradeId = dialogView.findViewById(R.id.inputTradeId);
        EditText inputCardId = dialogView.findViewById(R.id.inputCardId);
        CheckBox checkboxShiny = dialogView.findViewById(R.id.checkboxShiny);
        CheckBox checkboxPremium = dialogView.findViewById(R.id.checkboxPremium);
        Button btnOffer = dialogView.findViewById(R.id.btnOfferCard);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnOffer.setOnClickListener(v -> {
            String tradeId = inputTradeId.getText().toString().trim();
            String cardId = inputCardId.getText().toString().trim();
            boolean isShiny = checkboxShiny.isChecked();
            boolean isPremium = checkboxPremium.isChecked();

            if (!tradeId.isEmpty() && !cardId.isEmpty()) {
                offerCardAsUser2(tradeId, cardId, isShiny, isPremium);
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Please enter Trade ID and Card ID", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void getCardAndCreateTrade(int userId, int friendId, int offeredCardIdInt) {
        String url = "http://coms-3090-045.class.las.iastate.edu:8080/api/usercards/account/" + userId;

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null, response -> {
            try {
                for (int i = 0; i < response.length(); i++) {
                    JSONObject wrapperObj = response.getJSONObject(i);
                    JSONObject cardObj = wrapperObj.getJSONObject("card");

                    int cardId = cardObj.getInt("id");

                    if (cardId == offeredCardIdInt) {
                        boolean isShiny = wrapperObj.getBoolean("shiny");
                        boolean isPremium = wrapperObj.getBoolean("premium");
                        Log.d("isShiny", String.valueOf(isShiny));
                        Log.d("isPremium", String.valueOf(isPremium));
                        // Now call the trade creation method with correct values
                        createTradeRequest(userId, friendId, offeredCardIdInt, isShiny, isPremium);
                        return;
                    }
                }

                Toast.makeText(getApplicationContext(), "Card not found", Toast.LENGTH_SHORT).show();

            } catch (JSONException e) {
                Log.e("Parse Error", "JSON error: " + e.getMessage());
            }
        }, error -> {
            Log.e("Volley Error", "Error: " + error.getMessage());
        });

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

}
