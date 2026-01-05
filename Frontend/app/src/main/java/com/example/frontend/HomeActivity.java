package com.example.frontend;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.GridLayoutManager;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import org.java_websocket.handshake.ServerHandshake;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import android.animation.ValueAnimator;
import android.view.animation.LinearInterpolator;
import android.content.res.ColorStateList;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.AuthFailureError;

/**
 * Main activity that handles the core functionality of the application.
 * This activity manages the map interface, card collection, user profile,
 * and social features of the app. It implements OnMapReadyCallback for Google Maps
 * integration and MapWebSocketListener for real-time updates.
 */
public class HomeActivity extends AppCompatActivity implements OnMapReadyCallback, MapWebSocketListener {
    /** The radius in meters within which a user can collect cards */
    private static final float DEFAULT_COLLECTION_RADIUS_METERS = 100;
    private static final float PREMIUM_COLLECTION_RADIUS_METERS = 300;
    private float currentCollectionRadius = DEFAULT_COLLECTION_RADIUS_METERS;
    /** The Google Map instance used for displaying the game map */
    GoogleMap mMap;
    /** TextView displaying the current user's username */
    private TextView usernameText;
    /** TextView displaying the current user's level */
    private TextView levelText;
    /** TextView displaying the number of cards collected */
    private TextView cardsCollectedText;
    /** Counter for the number of cards collected by the user */
    private int cardsCollectedCount = 0;
    /** View containing the map fragment */
    private View mapView;
    /** RecyclerView for displaying the user's friends list */
    private RecyclerView friendsRecyclerView;
    /** Adapter for managing the friends list display */
    private FriendsAdapter friendsAdapter;
    /** The current user's unique identifier */
    private int userId;
    /** The current user's username */
    private String username;
    /** The current user's experience points */
    private int currentXP = 0;
    /** The experience points required to reach the next level */
    private int xpToNextLevel = 50;
    /** The current user's level */
    private int level = 1;
    /** Floating action button for adding new friends */
    private FloatingActionButton addFriendFab;
    /** Button for initiating chat */
    private Button chatButton;
    /** Floating action button for viewing incoming friend requests */
    private FloatingActionButton incomingRequestsFab;
    /** Floating action button for making a trade request*/
    private FloatingActionButton tradeFab;
    /** RecyclerView for displaying the user's card collection */
    private RecyclerView cardsRecyclerView;
    /** Adapter for managing the card collection display */
    private CardAdapter cardAdapter;
    /** Adapter for managing incoming friend requests */
    private IncomingRequestAdapter incomingRequestAdapter;
    /** Manager for handling WebSocket connections for map updates */
    private MapWebSocketManager webSocketManager;
    /** Map associating markers with their corresponding card data */
    Map<Marker, CardData> markerCardMap = new HashMap<>();
    /** Marker representing the current user's position on the map */
    private Marker playerMarker;
    /** Circle indicating the card collection radius around the player */
    private Circle collectionRadiusCircle;
    /** Flag indicating whether the player is in movement mode */
    private boolean isMovingMode = false;
    /** Floating action button for toggling movement mode */
    private FloatingActionButton moveButton;
    /** Floating action button for initiating chat */
    private FloatingActionButton chatFab;
    /** View containing the card search interface */
    private View cardSearchBar;
    /** Input field for searching cards */
    private TextInputEditText cardSearchInput;
    /** Button for executing card search */
    private MaterialButton cardSearchButton;
    /** Default location at Memorial Union */
    private static final LatLng MEMORIAL_UNION = new LatLng(42.0236, -93.6458);
    /** Speed at which the player moves on the map */
    private static final float PLAYER_MOVE_SPEED = 0.0001f;
    /** Floating action button for toggling premium status */
    private FloatingActionButton premiumStatusFab;
    /** Flag indicating whether the user is a premium user */
    private boolean isPremium = false;

    /**
     * Initializes the activity and sets up the user interface.
     * This method:
     * 1. Retrieves user data from the intent
     * 2. Initializes WebSocket connection
     * 3. Sets up all UI components
     * 4. Initializes the map
     * 5. Sets up navigation
     * 6. Loads user data
     *
     * @param savedInstanceState If the activity is being re-initialized after previously being shut down,
     *                          this Bundle contains the data it most recently supplied in onSaveInstanceState.
     *                          Otherwise it is null.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        try {
            // Get userId and username from intent
            userId = getIntent().getIntExtra("USER_ID", -1);
            username = getIntent().getStringExtra("USERNAME");
            
            if (userId == -1 || username == null) {
                Toast.makeText(this, "Error: User data not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            Log.d("WebSocket", "Initializing WebSocket for user: " + username + " (ID: " + userId + ")");
            
            // Initialize WebSocket
            webSocketManager = MapWebSocketManager.getInstance();
            webSocketManager.setListener(this);
            String wsUrl = "ws://10.90.72.138:8080/map/" + username;
            Log.d("WebSocket", "Connecting to: " + wsUrl);
            webSocketManager.connect(wsUrl);
            
            // Initialize views
            usernameText = findViewById(R.id.usernameText);
            levelText = findViewById(R.id.levelText);
            cardsCollectedText = findViewById(R.id.cardsCollectedText);
            friendsRecyclerView = findViewById(R.id.friendsRecyclerView);
            addFriendFab = findViewById(R.id.addFriendFab);
            tradeFab = findViewById(R.id.tradeFab);
            // Set up card search
            TextInputEditText cardSearchInput = findViewById(R.id.cardSearchInput);
            MaterialButton cardSearchButton = findViewById(R.id.cardSearchButton);
            
            // Set up search button click listener
            cardSearchButton.setOnClickListener(v -> {
                String query = cardSearchInput.getText().toString();
                cardAdapter.filter(query);
            });

            cardSearchBar = findViewById(R.id.cardSearchLayout);

            // Set up FAB click listener
            incomingRequestsFab = findViewById(R.id.incomingRequestsFab);
            moveButton = findViewById(R.id.moveButton);
            chatFab = findViewById(R.id.chatFab);
            // Set up FAB click listeners
            addFriendFab.setOnClickListener(v -> showAddFriendDialog());
            incomingRequestsFab.setOnClickListener(v -> showIncomingRequestsDialog());
            chatFab.setOnClickListener(v -> showChatConnectDialog());
            tradeFab.setOnClickListener(v -> showTradeDialog());
            moveButton.setOnClickListener(v -> toggleMoveMode());

            // Set up RecyclerView for friends
            friendsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            friendsAdapter = new FriendsAdapter(new ArrayList<>(), this);
            friendsRecyclerView.setAdapter(friendsAdapter);

            // Initialize map
            SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.mapFragment);
            if (mapFragment != null) {
                mapView = mapFragment.getView();
                mapFragment.getMapAsync(this);
            } else {
                Toast.makeText(this, "Error loading map", Toast.LENGTH_SHORT).show();
            }

            // Initialize cards RecyclerView
            cardsRecyclerView = findViewById(R.id.cardsRecyclerView);
            cardsRecyclerView.setLayoutManager(new GridLayoutManager(this, 2)); // Changed from 3 to 2 columns
            cardAdapter = new CardAdapter(this, card -> {
                // Handle card click here if needed
                // For now, we'll just show a toast
                Toast.makeText(this, "Card clicked: " + card.getName(), Toast.LENGTH_SHORT).show();
            });
            cardsRecyclerView.setAdapter(cardAdapter);

            // Set up bottom navigation
            setupBottomNavigation();

            // Set up window insets
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });

            // Load user data
            loadCards();
            loadXPData();
            
            // Initialize premium status FAB
            premiumStatusFab = findViewById(R.id.premiumStatusFab);
            premiumStatusFab.setOnClickListener(v -> showPremiumStatusDialog());

            // Load premium status
            loadPremiumStatus();
            
        } catch (Exception e) {
            Log.e("WebSocket", "Error in onCreate: " + e.getMessage());
            Toast.makeText(this, "Error initializing: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Updates the profile section of the UI with the current user's information.
     * This includes the username, level, and number of cards collected.
     *
     * @param username The username to display
     * @param level The current level to display
     * @param cardsCollected The number of cards collected to display
     */
    private void updateProfileUI(String username, int level, int cardsCollected) {
        try {
            usernameText.setText(username);
            levelText.setText("Level: " + level);
            cardsCollectedText.setText("Cards: " + cardsCollected + "/100");
        } catch (Exception e) {
            Toast.makeText(this, "Error updating profile: " + e.getMessage(), 
                         Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Callback method that is triggered when the map is ready to be used.
     * This method:
     * 1. Sets up basic map settings
     * 2. Positions the camera at Iowa State University
     * 3. Adds custom markers for collectible cards
     * 4. Sets up the player marker and collection radius
     * 5. Configures map interaction listeners
     *
     * @param googleMap The GoogleMap instance that is ready to be used
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        try {
            mMap = googleMap;
            // Enable basic map settings
            mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            mMap.getUiSettings().setZoomControlsEnabled(true);
            mMap.getUiSettings().setCompassEnabled(true);
            
            // Set initial camera position to Iowa State University
            LatLng isuLocation = new LatLng(42.0268, -93.6465);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(isuLocation, 15f));

            // Add new markers
            addCustomMarkers();

            // Load all existing dots
            reloadMapDots();
            
            // Set up marker click listener
            setupMarkerClickListener();
            
            // Disable default marker click behavior
            mMap.getUiSettings().setMapToolbarEnabled(false);
            
            // Add player marker at Memorial Union
            MarkerOptions playerOptions = new MarkerOptions()
                .position(MEMORIAL_UNION)
                .icon(vectorToBitmap(R.drawable.player_marker, Color.BLUE))
                .title("You")
                .flat(true)
                .anchor(0.5f, 0.5f); // Center the anchor point
            playerMarker = mMap.addMarker(playerOptions);

            // Add collection radius circle centered on player marker
            updateCollectionRadiusCircle();

            // Add map click listener for movement
            mMap.setOnMapClickListener(latLng -> {
                if (isMovingMode) {
                    movePlayerTo(latLng);
                    isMovingMode = false;
                    moveButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#34C6CE")));
                }
            });
            
        } catch (Exception e) {
            Toast.makeText(this, "Error setting up map: " + e.getMessage(), 
                         Toast.LENGTH_SHORT).show();
            Log.d("Map Error", Objects.requireNonNull(e.getMessage()));
        }
    }

    /**
     * Updates the collection radius circle based on premium status.
     */
    private void updateCollectionRadiusCircle() {
        // Remove existing circle if it exists
        if (collectionRadiusCircle != null) {
            collectionRadiusCircle.remove();
        }

        // Set radius based on premium status
        currentCollectionRadius = isPremium ? PREMIUM_COLLECTION_RADIUS_METERS : DEFAULT_COLLECTION_RADIUS_METERS;

        // Create new circle with appropriate color and radius
        CircleOptions circleOptions = new CircleOptions()
            .center(playerMarker.getPosition())
            .radius(currentCollectionRadius)
            .fillColor(isPremium ? Color.argb(30, 255, 255, 0) : Color.argb(30, 0, 0, 255)) // Yellow for premium, blue for normal
            .strokeColor(isPremium ? Color.argb(100, 255, 255, 0) : Color.argb(100, 0, 0, 255)) // Yellow for premium, blue for normal
            .strokeWidth(2);
        collectionRadiusCircle = mMap.addCircle(circleOptions);
    }

    /**
     * Converts a vector drawable resource to a BitmapDescriptor for use as a map marker.
     * This method is used to create custom markers with specific colors for different card rarities.
     *
     * @param vectorResId The resource ID of the vector drawable to convert
     * @param color The color to tint the vector drawable
     * @return A BitmapDescriptor that can be used as a map marker
     */
    BitmapDescriptor vectorToBitmap(int vectorResId, int color) {
        Drawable vectorDrawable = ContextCompat.getDrawable(this, vectorResId);
        if (vectorDrawable == null) {
            return BitmapDescriptorFactory.defaultMarker();
        }
        Bitmap bitmap = Bitmap.createBitmap(
            vectorDrawable.getIntrinsicWidth(),
            vectorDrawable.getIntrinsicHeight(), 
            Bitmap.Config.ARGB_8888
        );
        Canvas canvas = new Canvas(bitmap);
        vectorDrawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        DrawableCompat.setTint(vectorDrawable, color);
        vectorDrawable.draw(canvas);
        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    /**
     * Adds custom markers to the map representing collectible cards.
     * This method fetches card data from the server and creates markers with appropriate
     * colors based on card rarity. Each marker is associated with its corresponding card data.
     */
    private void addCustomMarkers() {
        String url = "http://10.90.72.138:8080/api/dots";
        Log.d("HomeActivity", "Fetching dots from: " + url);
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        Log.d("HomeActivity", "Received dots response: " + response.toString());
                        int totalDots = response.length();
                        Log.d("HomeActivity", "Total dots received: " + totalDots);
                        
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject dot = response.getJSONObject(i);
                            double latitude = dot.getDouble("latitude");
                            double longitude = dot.getDouble("longitude");
                            int cardId = dot.getInt("card");
                            char rarity = dot.getString("rarity").charAt(0);
                            boolean available = dot.getBoolean("available");
                            
                            Log.d("HomeActivity", String.format("Processing dot %d/%d: lat=%.6f, lng=%.6f, cardId=%d, rarity=%c, available=%b", 
                                i + 1, totalDots, latitude, longitude, cardId, rarity, available));
                            
                            // Only add markers for available cards
                            if (available) {
                                LatLng location = new LatLng(latitude, longitude);
                                
                                // Set marker color based on rarity
                                int color;
                                switch (rarity) {
                                    case 'L': color = Color.parseColor("#EA5555"); break; // Red for Legendary
                                    case 'R': color = Color.parseColor("#62D1E9"); break; // Blue for Rare
                                    case 'U': color = Color.parseColor("#62E96B"); break; // Green for Uncommon
                                    case 'C': color = Color.parseColor("#E9CE62"); break; // Yellow for Common
                                    default: color = Color.GRAY;
                                }

                                // Create marker with smaller clickable area
                                MarkerOptions markerOptions = new MarkerOptions()
                                        .position(location)
                                        .icon(vectorToBitmap(R.drawable.marker_uncollected, color))
                                        .anchor(0.5f, 0.5f) // Center the marker
                                        .zIndex(1); // Ensure markers are above other map elements

                                // Add marker to map
                                Marker marker = mMap.addMarker(markerOptions);
                                Log.d("HomeActivity", "Added marker at: " + location.toString());
                                
                                // Store card data for collection
                                if (marker != null) {
                                    CardData cardData = new CardData(cardId, rarity, "Card " + cardId);
                                    cardData.setLocation(location);
                                    cardData.setCollected(false);
                                    markerCardMap.put(marker, cardData);
                                    Log.d("HomeActivity", "Successfully added marker to tracking map");
                                } else {
                                    Log.e("HomeActivity", "Failed to add marker to map");
                                }
                            } else {
                                Log.d("HomeActivity", "Skipping unavailable card");
                            }
                        }
                        Log.d("HomeActivity", "Finished processing all dots. Total markers added: " + markerCardMap.size());
                    } catch (JSONException e) {
                        Log.e("HomeActivity", "Error parsing dot data: " + e.getMessage());
                        Toast.makeText(this, "Error loading map data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("HomeActivity", "Error fetching dots: " + error.getMessage());
                    if (error.networkResponse != null) {
                        Log.e("HomeActivity", "Network response code: " + error.networkResponse.statusCode);
                    }
                    Toast.makeText(this, "Error loading map data", Toast.LENGTH_SHORT).show();
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Sets up the bottom navigation bar with four main sections:
     * 1. Map - Shows the game map and card collection interface
     * 2. Cards - Displays the user's card collection
     * 3. Friends - Shows the friends list and social features
     * 4. Profile - Displays user profile information
     * 
     * Each tab manages the visibility of appropriate UI components and loads relevant data.
     */
    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_map) {
                tradeFab.setVisibility(View.GONE);
                mapView.setVisibility(View.VISIBLE);
                friendsRecyclerView.setVisibility(View.GONE);
                addFriendFab.setVisibility(View.GONE);
                incomingRequestsFab.setVisibility(View.GONE);
                chatFab.setVisibility(View.GONE);
                cardsRecyclerView.setVisibility(View.GONE);
                cardSearchBar.setVisibility(View.GONE);
                moveButton.setVisibility(View.VISIBLE);  // Show move button on map tab
                return true;
            } else if (itemId == R.id.nav_cards) {
                tradeFab.setVisibility(View.GONE);
                mapView.setVisibility(View.GONE);
                friendsRecyclerView.setVisibility(View.GONE);
                addFriendFab.setVisibility(View.GONE);
                incomingRequestsFab.setVisibility(View.GONE);
                chatFab.setVisibility(View.GONE);
                cardsRecyclerView.setVisibility(View.VISIBLE);
                cardSearchBar.setVisibility(View.VISIBLE);
                moveButton.setVisibility(View.GONE);  // Hide move button on cards tab
                loadCards();
                return true;
            } else if (itemId == R.id.nav_friends) {
                mapView.setVisibility(View.GONE);
                friendsRecyclerView.setVisibility(View.VISIBLE);
                addFriendFab.setVisibility(View.VISIBLE);
                incomingRequestsFab.setVisibility(View.VISIBLE);
                chatFab.setVisibility(View.VISIBLE);
                tradeFab.setVisibility(View.VISIBLE);
                cardsRecyclerView.setVisibility(View.GONE);
                cardSearchBar.setVisibility(View.GONE);
                moveButton.setVisibility(View.GONE);  // Hide move button on friends tab
                loadFriends();
                return true;
            } else if (itemId == R.id.nav_profile) {
                Intent intent = new Intent(this, ProfileCustomActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("USERNAME", username);
                startActivity(intent);
                tradeFab.setVisibility(View.GONE);
                mapView.setVisibility(View.GONE);
                friendsRecyclerView.setVisibility(View.GONE);
                addFriendFab.setVisibility(View.GONE);
                incomingRequestsFab.setVisibility(View.GONE);
                chatFab.setVisibility(View.GONE);
                cardsRecyclerView.setVisibility(View.GONE);
                cardSearchBar.setVisibility(View.GONE);
                moveButton.setVisibility(View.GONE);  // Hide move button on profile tab
                return true;
            }
            return false;
        });
    }

    /**
     * Loads the current user's friends list from the server and updates the UI.
     * This method makes a network request to fetch the friends list and updates
     * the friends RecyclerView with the received data.
     */
    private void loadFriends() {
        String url = "http://10.90.72.138:8080/api/friends/" + userId;
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    List<Friend> friends = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject friendObj = response.getJSONObject(i);
                            String username = friendObj.getString("username");
                            int friendId = friendObj.getInt("id");
                            friends.add(new Friend(username, friendId));
                        } catch (JSONException e) {
                            Toast.makeText(this, "Error parsing friend data", Toast.LENGTH_SHORT).show();
                        }
                    }
                    friendsAdapter.updateFriends(friends);
                },
                error -> Toast.makeText(this, "Error loading friends", Toast.LENGTH_SHORT).show()
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Gets the current user's ID.
     *
     * @return The user's unique identifier
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Refreshes the friends list by reloading it from the server.
     * This is typically called after friend-related operations like accepting requests.
     */
    public void refreshFriendsList() {
        loadFriends();
    }

    /**
     * Shows a dialog for adding a new friend.
     * The dialog includes an input field for the friend's username and buttons
     * for sending the request or canceling the operation.
     */
    private void showAddFriendDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_friend, null);
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        AlertDialog dialog = builder.setView(dialogView).create();
        
        // Make dialog background semi-transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.8f);
        }

        // Get dialog views
        TextInputEditText usernameInput = dialogView.findViewById(R.id.usernameInput);
        MaterialButton cancelButton = dialogView.findViewById(R.id.cancelButton);
        MaterialButton sendRequestButton = dialogView.findViewById(R.id.sendRequestButton);

        // Set up button clicks
        cancelButton.setOnClickListener(v -> dialog.dismiss());
        
        sendRequestButton.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            if (username.isEmpty()) {
                usernameInput.setError("Please enter a username");
                return;
            }
            sendFriendRequest(username, dialog);
        });

        dialog.show();
    }

    /**
     * Shows a dialog for connecting to chat with another user.
     * The dialog verifies that the target user is a friend before allowing
     * the chat connection to be established.
     */
    private void showChatConnectDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_chat_connect, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        AlertDialog dialog = builder.setView(dialogView).create();

        // Make dialog background semi-transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.8f);
        }

        // Get dialog views
        TextInputEditText usernameInput = dialogView.findViewById(R.id.usernameInput);
        MaterialButton cancelButton = dialogView.findViewById(R.id.cancelButton);
        MaterialButton openChatButton = dialogView.findViewById(R.id.openChatButton);
        dialog.show();

        // Set up button clicks
        cancelButton.setOnClickListener(v -> dialog.dismiss());

        openChatButton.setOnClickListener(v -> {
            String theirUsername = usernameInput.getText().toString().trim();
            if (theirUsername.isEmpty()) {
                usernameInput.setError("Please enter a username");
                return;
            }

            // Check if the entered username is in the friends list
            boolean isFriend = false;
            for (Friend friend : friendsAdapter.getFriends()) {
                if (friend.getUsername().equals(theirUsername)) {
                    isFriend = true;
                    break;
                }
            }

            if (!isFriend) {
                usernameInput.setError("You can only chat with friends");
                return;
            }

            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.putExtra("THEIR_USERNAME", theirUsername);
            intent.putExtra("USERNAME", username);
            startActivity(intent);
            finish();
        });
    }
    private void showTradeDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_trade_request, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        AlertDialog dialog = builder.setView(dialogView).create();

        // Make dialog background semi-transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.8f);
        }

        // Get dialog views
        TextInputEditText usernameInput = dialogView.findViewById(R.id.usernameInput);
        MaterialButton cancelButton = dialogView.findViewById(R.id.cancelButton);
        MaterialButton openTradeButton = dialogView.findViewById(R.id.openTradeButton);
        dialog.show();

        // Set up button clicks
        cancelButton.setOnClickListener(v -> dialog.dismiss());

        openTradeButton.setOnClickListener(v -> {
            String theirUsername = usernameInput.getText().toString().trim();
            if (theirUsername.isEmpty()) {
                usernameInput.setError("Please enter a username");
                return;
            }

            // Check if the entered username is in the friends list
            boolean isFriend = false;
            for (Friend friend : friendsAdapter.getFriends()) {
                if (friend.getUsername().equals(theirUsername)) {
                    isFriend = true;
                    break;
                }
            }

            if (!isFriend) {
                usernameInput.setError("You can only trade with friends");
                return;
            }

            Intent intent = new Intent(this, TradeActivity.class);
            intent.putExtra("USER_ID", userId);
            intent.putExtra("THEIR_USERNAME", theirUsername);
            intent.putExtra("USERNAME", username);
            startActivity(intent);

        });
    }
    /**
     * Sends a friend request to another user.
     * This method first verifies the existence of the target user and then
     * sends the friend request if the user exists.
     *
     * @param username The username of the user to send the friend request to
     * @param dialog The dialog to dismiss after the request is sent
     */
    private void sendFriendRequest(String username, AlertDialog dialog) {
        // First, get the user ID from the username
        String getUserUrl = "http://10.90.72.138:8080/api/accounts/username/" + username;
        
        JsonObjectRequest getUserRequest = new JsonObjectRequest(
                Request.Method.GET,
                getUserUrl,
                null,
                response -> {
                    try {
                        int theirUserId = response.getInt("id");
                        sendOutgoingRequest(theirUserId, dialog);
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parsing user data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    String errorMessage = "Error finding user";
                    if (error.networkResponse != null && error.networkResponse.statusCode == 404) {
                        errorMessage = "User not found";
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(getUserRequest);
    }

    /**
     * Sends an outgoing friend request to a specific user.
     * This method makes the actual network request to create the friend request.
     *
     * @param theirUserId The ID of the user to send the request to
     * @param dialog The dialog to dismiss after the request is sent
     */
    private void sendOutgoingRequest(int theirUserId, AlertDialog dialog) {
        String url = "http://10.90.72.138:8080/api/friends/outgoingRequests/" + userId + "/" + theirUserId;
        
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,
                response -> {
                    dialog.dismiss();
                    Toast.makeText(this, "Friend request sent!", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    String errorMessage = "Error sending friend request";
                    if (error.networkResponse != null) {
                        switch (error.networkResponse.statusCode) {
                            case 404:
                                errorMessage = "User not found";
                                break;
                            case 400:
                                errorMessage = "Already friends or request exists";
                                break;
                            case 500:
                                errorMessage = "Server error - Please try again";
                                break;
                        }
                    }
//                    Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Shows a dialog displaying incoming friend requests.
     * The dialog allows the user to accept or decline each request.
     */
    private void showIncomingRequestsDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_incoming_requests, null);
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        AlertDialog dialog = builder.setView(dialogView).create();
        
        // Make dialog background semi-transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.8f);
        }

        // Set up RecyclerView
        RecyclerView requestsRecyclerView = dialogView.findViewById(R.id.incomingRequestsRecyclerView);
        requestsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        incomingRequestAdapter = new IncomingRequestAdapter(this, new IncomingRequestAdapter.OnRequestActionListener() {
            @Override
            public void onAccept(int theirUserId) {
                acceptFriendRequest(theirUserId, dialog);
                deleteFriendRequest(theirUserId, dialog);
            }

            @Override
            public void onDecline(int theirUserId) {
                deleteFriendRequest(theirUserId, dialog);
            }
        });
        requestsRecyclerView.setAdapter(incomingRequestAdapter);

        // Set up close button
        MaterialButton closeButton = dialogView.findViewById(R.id.closeButton);
        closeButton.setOnClickListener(v -> dialog.dismiss());

        // Load incoming requests
        loadIncomingRequests(dialog);

        dialog.show();
    }

    /**
     * Loads incoming friend requests from the server and updates the UI.
     * This method fetches pending friend requests and displays them in the
     * incoming requests dialog.
     *
     * @param dialog The dialog to update with the loaded requests
     */
    private void loadIncomingRequests(AlertDialog dialog) {
        String url = "http://10.90.72.138:8080/api/friends/incomingRequests/" + userId;
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    List<Friend> requests = new ArrayList<>();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject userObj = response.getJSONObject(i);
                            String username = userObj.getString("username");
                            int theirUserId = userObj.getInt("id");
                            requests.add(new Friend(username, theirUserId));
                        } catch (JSONException e) {
                            Toast.makeText(this, "Error parsing request data", Toast.LENGTH_SHORT).show();
                        }
                    }
                    incomingRequestAdapter.updateRequests(requests);
                },
                error -> Toast.makeText(this, "Error loading friend requests", Toast.LENGTH_SHORT).show()
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Accepts a friend request from another user.
     * This method updates the friendship status on the server and refreshes
     * the friends list.
     *
     * @param theirUserId The ID of the user who sent the request
     * @param dialog The dialog to dismiss after accepting the request
     */
    private void acceptFriendRequest(int theirUserId, AlertDialog dialog) {
        String url = "http://10.90.72.138:8080/api/friends/" + userId + "/" + theirUserId;
        
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,
                response -> {
                    // For POST requests, we consider it successful even with empty response
                    dialog.dismiss();
                    Toast.makeText(this, "Friend request accepted!", Toast.LENGTH_SHORT).show();
                    loadFriends();
                },
                error -> {
                    // Only show error if it's not a 204 No Content response
                    if (error.networkResponse != null && error.networkResponse.statusCode != 204) {
                        Toast.makeText(this, "Error accepting friend request", Toast.LENGTH_SHORT).show();
                    } else {
                        // Treat 204 as success
                        dialog.dismiss();
                        Toast.makeText(this, "Friend request accepted!", Toast.LENGTH_SHORT).show();
                        loadFriends();
                    }
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Deletes a friend request from the incoming requests list.
     * This is used when declining a friend request or after accepting it.
     *
     * @param theirUserId The ID of the user who sent the request
     * @param dialog The dialog to update after deleting the request
     */
    private void deleteFriendRequest(int theirUserId, AlertDialog dialog) {
        String url = "http://10.90.72.138:8080/api/friends/incomingRequests/" + userId + "/" + theirUserId;
        
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                response -> {
                    Toast.makeText(this, "Friend request deleted", Toast.LENGTH_SHORT).show();
                    loadIncomingRequests(dialog);
                },
                error -> Toast.makeText(this, "Error declining friend request", Toast.LENGTH_SHORT).show()
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Loads the user's card collection from the server.
     * This method fetches the user's cards and updates the card RecyclerView
     * with the received data. It also updates the profile UI with the new
     * card count.
     */
    private void loadCards() {
        String url = "http://10.90.72.138:8080/api/usercards/account/" + userId;
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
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
                    // Update profile UI with new card count
                    updateProfileUI(username, level, getCardsCollectedCount());
                },
                error -> {
                    Log.e("Card Load Error", "Error loading cards: " + error.getMessage());
                    Toast.makeText(this, "Error loading cards", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Checks if a card marker is within the collection radius of the player.
     *
     * @param markerPosition The position of the card marker
     * @param playerPosition The current position of the player
     * @return true if the marker is within collection range, false otherwise
     */
    private boolean isWithinCollectionRange(LatLng markerPosition, LatLng playerPosition) {
        float[] results = new float[1];
        Location.distanceBetween(
            playerPosition.latitude, playerPosition.longitude,
            markerPosition.latitude, markerPosition.longitude,
            results
        );
        return results[0] <= currentCollectionRadius;
    }

    /**
     * Handles the collection of a card when the player is within range.
     * This method:
     * 1. Verifies the card hasn't been collected
     * 2. Sends a collect request through WebSocket
     * 3. Updates local state
     * 4. Refreshes the UI
     *
     * @param cardData The data of the card being collected
     * @param marker The marker representing the card on the map
     */
    void collectCard(CardData cardData, Marker marker) {
        Log.d("Card Collection", "Starting collectCard for cardId: " + cardData.getCardId());
        if (cardData.isCollected()) {
            Log.d("Card Collection", "Card already collected, skipping");
            return;
        }

        // Determine if card is shiny (1 in 2 chance)
        boolean isShiny = (int)(Math.random() * 2) == 0;
        cardData.setShiny(isShiny);

        // Determine if card is premium (1 in 2 chance)
        boolean isPremium = (int)(Math.random() * 2) == 0;
        cardData.setPremium(isPremium);
        Log.d("Card Collection", "Card " + cardData.getCardId() + " premium status: " + (isPremium ? "PREMIUM" : "NOT PREMIUM"));
        Log.d("Card Collection", "Card " + cardData.getCardId() + " shiny status: " + (isShiny ? "SHINY" : "NOT SHINY"));

        // Send collect request through WebSocket
        Log.d("Card Collection", "Sending collect request through WebSocket");
        webSocketManager.sendCollectCardRequest(
            cardData.getCardId(),
            userId,
            marker.getPosition().latitude,
            marker.getPosition().longitude
        );
            
        // Update local state
        cardData.setCollected(true);
        
        // Remove the marker from the map
        if (marker != null) {
            marker.remove();
            markerCardMap.remove(marker);
            Log.d("Card Collection", "Marker removed from map and tracking map");
        }
            
        // Refresh cards list and reload remaining dots
        loadCards();
        increaseXP(userId);

        // Get all user cards to find the correct UserCard ID
        String userCardsUrl = "http://10.90.72.138:8080/api/usercards/account/" + userId;
        JsonArrayRequest userCardsRequest = new JsonArrayRequest(
            Request.Method.GET,
            userCardsUrl,
            null,
            response -> {
                try {
                    Log.d("Card Collection", "Got user cards response, length: " + response.length());
                    // Find the UserCard with matching card ID
                    for (int i = response.length() - 1; i >= 0; i--) {
                        JSONObject userCard = response.getJSONObject(i);
                        JSONObject card = userCard.getJSONObject("card");
                        int responseCardId = card.getInt("id");
                        Log.d("Card Collection", "Checking card ID: " + responseCardId + " against collected card ID: " + (cardData.getCardId() + 20));
                        if (responseCardId == (cardData.getCardId() + 20)) {
                            long userCardId = userCard.getLong("id");
                            Log.d("Card Collection", "Found matching UserCard ID: " + userCardId);
                            
                            // Make PUT requests for shiny and premium status
                            boolean[] requestsCompleted = {false, false}; // Track completion of both requests
                            
                            if (isShiny) {
                                String shinyUrl = "http://10.90.72.138:8080/api/usercards/shiny/" + userCardId;
                                Log.d("Card Collection", "Making shiny PUT request to: " + shinyUrl);
                                JsonObjectRequest shinyRequest = new JsonObjectRequest(
                                    Request.Method.PUT,
                                    shinyUrl,
                                    null,
                                    shinyResponse -> {
                                        Log.d("Card Collection", "Shiny PUT request successful");
                                        requestsCompleted[0] = true;
                                        if (requestsCompleted[0] && requestsCompleted[1]) {
                                            showCardCollectionDialog(cardData);
                                        }
                                    },
                                    error -> {
                                        Log.e("Card Collection", "Error marking card as shiny: " + error.getMessage());
                                        if (error.networkResponse != null) {
                                            Log.e("Card Collection", "Network response code: " + error.networkResponse.statusCode);
                                            try {
                                                String errorBody = new String(error.networkResponse.data, "UTF-8");
                                                Log.e("Card Collection", "Error response body: " + errorBody);
                                            } catch (Exception e) {
                                                Log.e("Card Collection", "Error reading error response body: " + e.getMessage());
                                            }
                                        }
                                        requestsCompleted[0] = true;
                                        if (requestsCompleted[0] && requestsCompleted[1]) {
                                            showCardCollectionDialog(cardData);
                                        }
                                    }
                                );
                                VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(shinyRequest);
                            } else {
                                requestsCompleted[0] = true;
                            }

                            if (isPremium) {
                                Log.d("Card Collection", "Building premium URL for userCardId: " + userCardId);
                                String premiumUrl = "http://10.90.72.138:8080/api/usercards/premium/" + userCardId;
                                Log.d("Card Collection", "Making premium PUT request to: " + premiumUrl);
                                JsonObjectRequest premiumRequest = new JsonObjectRequest(
                                    Request.Method.PUT,
                                    premiumUrl,
                                    null,
                                    premiumResponse -> {
                                        Log.d("Card Collection", "Premium PUT request successful");
                                        requestsCompleted[1] = true;
                                        if (requestsCompleted[0] && requestsCompleted[1]) {
                                            showCardCollectionDialog(cardData);
                                        }
                                    },
                                    error -> {
                                        Log.e("Card Collection", "Error marking card as premium: " + error.getMessage());
                                        if (error.networkResponse != null) {
                                            Log.e("Card Collection", "Network response code: " + error.networkResponse.statusCode);
                                            try {
                                                String errorBody = new String(error.networkResponse.data, "UTF-8");
                                                Log.e("Card Collection", "Error response body: " + errorBody);
                                            } catch (Exception e) {
                                                Log.e("Card Collection", "Error reading error response body: " + e.getMessage());
                                            }
                                        }
                                        requestsCompleted[1] = true;
                                        if (requestsCompleted[0] && requestsCompleted[1]) {
                                            showCardCollectionDialog(cardData);
                                        }
                                    }
                                );
                                VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(premiumRequest);
                            } else {
                                requestsCompleted[1] = true;
                            }

                            // If neither request is needed, show dialog immediately
                            if (!isShiny && !isPremium) {
                                showCardCollectionDialog(cardData);
                            }
                            break;
                        }
                    }
                } catch (JSONException e) {
                    Log.e("Card Collection", "Error parsing user cards response: " + e.getMessage());
                }
            },
            error -> {
                Log.e("Card Collection", "Error fetching user cards: " + error.getMessage());
                if (error.networkResponse != null) {
                    Log.e("Card Collection", "Network response code: " + error.networkResponse.statusCode);
                }
            }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(userCardsRequest);

        // Clear existing markers
        for (Marker existingMarker : markerCardMap.keySet()) {
            existingMarker.remove();
        }
        markerCardMap.clear();

        // Reload all markers
        reloadMapDots();
    }

    /**
     * Shows a dialog displaying the collected card.
     * The dialog shows the card's image, name, dex number, and rarity.
     * The dialog can be dismissed by tapping anywhere.
     *
     * @param cardData The data of the card that was collected
     */
    void showCardCollectionDialog(CardData cardData) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_card_collected, null);
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        AlertDialog dialog = builder.setView(dialogView).create();
        
        // Make dialog background semi-transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.8f);
        }

        // Get dialog views
        ImageView cardImage = dialogView.findViewById(R.id.cardImage);
        TextView cardName = dialogView.findViewById(R.id.cardName);
        TextView cardDex = dialogView.findViewById(R.id.cardDex);
        TextView cardRarity = dialogView.findViewById(R.id.cardRarity);
        MaterialCardView cardContainer = dialogView.findViewById(R.id.cardContainer);
        ImageView shinyIndicator = dialogView.findViewById(R.id.shinyIndicator);
        ImageView premiumIndicator = dialogView.findViewById(R.id.premiumIndicator);

        // Fetch actual card data from server
        String cardUrl = "http://10.90.72.138:8080/api/cards/" + (cardData.getCardId() + 20);
        JsonObjectRequest cardRequest = new JsonObjectRequest(
            Request.Method.GET,
            cardUrl,
            null,
            response -> {
                try {
                    String actualCardName = response.getString("name");
                    int dex = response.getInt("dex");
                    
                    // Update UI with actual card data
                    if (cardName != null) {
                        cardName.setText(actualCardName);
                    }
                    if (cardDex != null) {
                        cardDex.setText("Dex: " + dex);
                    }
                    if (cardRarity != null) {
                        cardRarity.setText("Rarity: " + cardData.getRarity());
                    }

                    // Set card image
                    if (cardImage != null) {
                        try {
                            String imageName = "art" + String.format("%03d", cardData.getCardId());
                            int imageResId = getResources().getIdentifier(
                                imageName, 
                                "drawable",
                                getPackageName()
                            );
                            
                            if (imageResId != 0) {
                                cardImage.setImageResource(imageResId);
                            } else {
                                cardImage.setImageResource(R.drawable.card_placeholder);
                            }
                        } catch (Exception e) {
                            cardImage.setImageResource(R.drawable.card_placeholder);
                        }
                    }

                    // Set card background color based on rarity
                    if (cardContainer != null) {
                        int backgroundColor;
                        switch(cardData.getRarity()) {
                            case 'L':
                                backgroundColor = Color.parseColor("#EA5555"); // Red for Legendary
                                break;
                            case 'R':
                                backgroundColor = Color.parseColor("#62D1E9"); // Blue for Rare 
                                break;
                            case 'U':
                                backgroundColor = Color.parseColor("#62E96B"); // Green for Uncommon
                                break;
                            default:
                                backgroundColor = Color.parseColor("#E9CE62"); // Yellow for Common
                                break;
                        }
                        cardContainer.setCardBackgroundColor(backgroundColor);
                    }
                    if (shinyIndicator != null) {
                        Log.d("Card Dialog", "isShiny: " + cardData.isShiny());
                        Log.d("Card Dialog", "Shiny indicator drawable: " + (shinyIndicator.getDrawable() != null ? "exists" : "null"));
                        Log.d("Card Dialog", "Shiny indicator visibility before: " + shinyIndicator.getVisibility());
                        int visibility = cardData.isShiny() ? View.VISIBLE : View.GONE;
                        Log.d("Card Dialog", "Setting shiny visibility to: " + visibility);
                        shinyIndicator.setVisibility(visibility);
                        Log.d("Card Dialog", "Shiny indicator visibility after: " + shinyIndicator.getVisibility());
                    } else {
                        Log.e("Card Dialog", "Shiny indicator is null!");
                    }

                    if (premiumIndicator != null) {
                        Log.d("Card Dialog", "isPremium: " + cardData.isPremium());
                        Log.d("Card Dialog", "Premium indicator drawable: " + (premiumIndicator.getDrawable() != null ? "exists" : "null"));
                        Log.d("Card Dialog", "Premium indicator visibility before: " + premiumIndicator.getVisibility());
                        int visibility = cardData.isPremium() ? View.VISIBLE : View.GONE;
                        Log.d("Card Dialog", "Setting premium visibility to: " + visibility);
                        premiumIndicator.setVisibility(visibility);
                        Log.d("Card Dialog", "Premium indicator visibility after: " + premiumIndicator.getVisibility());
                        
                        // Force a redraw of the indicator
                        premiumIndicator.invalidate();
                        premiumIndicator.requestLayout();
                    } else {
                        Log.e("Card Dialog", "Premium indicator is null!");
                    }
                } catch (JSONException e) {
                    Log.e("Card Dialog", "Error parsing card data: " + e.getMessage());
                }
            },
            error -> Log.e("Card Dialog", "Error fetching card data: " + error.getMessage())
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(cardRequest);

        // Set up click listener to dismiss dialog
        dialogView.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    /**
     * Reloads all card markers on the map.
     * This method clears existing markers and fetches the latest card data
     * from the server to update the map display.
     */
    private void reloadMapDots() {
        // Clear existing markers
        for (Marker marker : markerCardMap.keySet()) {
            marker.remove();
        }
        markerCardMap.clear();

        // Reload dots from backend
        String url = "http://10.90.72.138:8080/api/dots";
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject dot = response.getJSONObject(i);
                            double latitude = dot.getDouble("latitude");
                            double longitude = dot.getDouble("longitude");
                            int cardId = dot.getInt("card");
                            char rarity = dot.getString("rarity").charAt(0);
                            boolean available = dot.getBoolean("available");

                            // Only add markers for available cards
                            if (available) {
                                LatLng location = new LatLng(latitude, longitude);
                                
                                // Set marker color based on rarity
                                int color;
                                switch (rarity) {
                                    case 'L': color = Color.parseColor("#EA5555"); break; // Red for Legendary
                                    case 'R': color = Color.parseColor("#62D1E9"); break; // Blue for Rare
                                    case 'U': color = Color.parseColor("#62E96B"); break; // Green for Uncommon
                                    case 'C': color = Color.parseColor("#E9CE62"); break; // Yellow for Common
                                    default: color = Color.GRAY;
                                }

                                // Create marker with smaller clickable area
                                MarkerOptions markerOptions = new MarkerOptions()
                                        .position(location)
                                        .icon(vectorToBitmap(R.drawable.marker_uncollected, color))
                                        .anchor(0.5f, 0.5f) // Center the marker
                                        .zIndex(1); // Ensure markers are above other map elements

                                // Add marker to map
                                Marker marker = mMap.addMarker(markerOptions);
                                
                                // Store card data for collection
                                if (marker != null) {
                                    // Use a default name if we can't fetch it
                                    String cardName = "Card " + cardId;
                                    CardData cardData = new CardData(cardId, rarity, cardName);
                                    cardData.setLocation(location);
                                    cardData.setCollected(false);
                                    markerCardMap.put(marker, cardData);
                                }
                            }
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parsing dot data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error loading dots", Toast.LENGTH_SHORT).show()
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Callback method triggered when a card is collected by any user.
     * This method:
     * 1. Removes the collected card's marker from the map
     * 2. Updates the local card collection if the current user collected it
     * 3. Reloads the remaining dots on the map
     *
     * @param cardId The ID of the card that was collected
     * @param collectorUserId The ID of the user who collected the card
     */
    @Override
    public void onCardCollected(int cardId, int collectorUserId) {
        Log.d("WebSocket", "onCardCollected called with cardId: " + cardId + ", collectorUserId: " + collectorUserId);
        runOnUiThread(() -> {
            Log.d("WebSocket", "Inside runOnUiThread for onCardCollected");
            
            // Find and remove the collected card's marker
            for (Map.Entry<Marker, CardData> entry : markerCardMap.entrySet()) {
                if (entry.getValue().getCardId() == cardId) {
                    entry.getKey().remove();
                    markerCardMap.remove(entry.getKey());
                    break;
                }
            }
            
            // If the current user collected the card, update their collection
            if (collectorUserId == userId) {
                loadCards();
                increaseXP(userId);
            }
            
            // Reload remaining dots to ensure map is up to date
            reloadMapDots();
        });
    }

    /**
     * Callback method triggered when a card's status or location is updated.
     * This method:
     * 1. Removes the card marker if it was collected
     * 2. Updates the marker position if the card moved
     * 3. Reloads the map dots if necessary
     *
     * @param cardId The ID of the card that was updated
     * @param newLocation The new location of the card
     * @param newStatus The new status of the card
     */
    @Override
    public void onCardUpdated(int cardId, LatLng newLocation, String newStatus) {
        runOnUiThread(() -> {
            // If card is collected, remove it
            if (newStatus.equals("collected")) {
                for (Map.Entry<Marker, CardData> entry : markerCardMap.entrySet()) {
                    if (entry.getValue().getCardId() == cardId) {
                        entry.getKey().remove();
                        markerCardMap.remove(entry.getKey());
                        break;
                    }
                }
                // Reload remaining dots
                reloadMapDots();
            } else {
                // Update marker position and status
                for (Map.Entry<Marker, CardData> entry : markerCardMap.entrySet()) {
                    if (entry.getValue().getCardId() == cardId) {
                        entry.getKey().setPosition(newLocation);
                        entry.getValue().setLocation(newLocation);
                        break;
                    }
                }
            }
        });
    }

    /**
     * Callback method triggered when the WebSocket connection is established.
     * Displays a toast message to inform the user that they are connected to map updates.
     *
     * @param handshakedata The handshake data from the server
     */
    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {
        Log.d("WebSocket", "WebSocket connection opened");
        runOnUiThread(() -> Toast.makeText(this, "Connected to map updates", Toast.LENGTH_SHORT).show());
    }

    /**
     * Callback method triggered when a new card appears on the map.
     * Adds a new marker for the card with appropriate styling based on rarity.
     *
     * @param cardId The ID of the new card
     * @param cardName The name of the new card
     * @param location The location where the card appeared
     * @param rarity The rarity of the card
     */
    @Override
    public void onCardAppeared(int cardId, String cardName, LatLng location, char rarity) {
        runOnUiThread(() -> addCardMarker(cardId, cardName, location, rarity));
    }

    /**
     * Callback method triggered when the WebSocket connection is closed.
     * Logs the closure reason and displays a toast message to the user.
     *
     * @param code The status code indicating why the connection was closed
     * @param reason A description of why the connection was closed
     * @param remote Whether the closure was initiated by the remote endpoint
     */
    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        Log.d("WebSocket", "WebSocket connection closed. Code: " + code + ", Reason: " + reason);
        runOnUiThread(() -> Toast.makeText(this, "Map connection closed", Toast.LENGTH_SHORT).show());
    }

    /**
     * Callback method triggered when a WebSocket error occurs.
     * Logs the error and displays a toast message to the user.
     *
     * @param ex The exception that caused the error
     */
    @Override
    public void onWebSocketError(Exception ex) {
        Log.e("WebSocket", "WebSocket error: " + ex.getMessage());
        runOnUiThread(() -> Toast.makeText(this, "Map connection error: " + ex.getMessage(), Toast.LENGTH_SHORT).show());
    }

    /**
     * Adds a new card marker to the map with appropriate styling.
     * This method:
     * 1. Determines the marker color based on card rarity
     * 2. Creates and positions the marker
     * 3. Associates the marker with its card data
     *
     * @param cardId The ID of the card to add
     * @param cardName The name of the card
     * @param location The location where to place the marker
     * @param rarity The rarity of the card
     */
    void addCardMarker(int cardId, String cardName, LatLng location, char rarity) {
        Log.d("Card Marker", "Adding card marker for cardId: " + cardId);
        // Set marker color based on rarity
        int color;
        switch (rarity) {
            case 'L': color = Color.parseColor("#EA5555"); break; // Red for Legendary
            case 'R': color = Color.parseColor("#62D1E9"); break; // Blue for Rare
            case 'U': color = Color.parseColor("#62E96B"); break; // Green for Uncommon
            case 'C': color = Color.parseColor("#E9CE62"); break; // Yellow for Common
            default: color = Color.GRAY;
        }

        // Create marker with smaller clickable area
        MarkerOptions markerOptions = new MarkerOptions()
            .position(location)
            .icon(vectorToBitmap(R.drawable.marker_uncollected, color))
            .anchor(0.5f, 0.5f) // Center the marker
            .zIndex(1); // Ensure markers are above other map elements

        Marker marker = mMap.addMarker(markerOptions);
        if (marker != null) {
            CardData cardData = new CardData(cardId, rarity, cardName);
            cardData.setLocation(location);
            cardData.setCollected(false);
            markerCardMap.put(marker, cardData);
            Log.d("Card Marker", "Successfully added card " + cardId + " to markerCardMap");
        } else {
            Log.e("Card Marker", "Failed to add marker for card " + cardId);
        }
    }

    /**
     * Cleans up resources when the activity is destroyed.
     * Specifically, disconnects the WebSocket connection to prevent memory leaks.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webSocketManager != null) {
            webSocketManager.disconnect();
        }
    }

    /**
     * Toggles the movement mode for the player marker.
     * When enabled, allows the player to tap on the map to move their marker.
     * Updates the UI to reflect the current movement mode state.
     */
    private void toggleMoveMode() {
        isMovingMode = !isMovingMode;
        if (isMovingMode) {
            moveButton.setBackgroundTintList(ColorStateList.valueOf(Color.rgb(255, 152, 0)));
            Toast.makeText(this, "Tap on map to move", Toast.LENGTH_SHORT).show();
            // Update marker click listener to only handle movement
        } else {
            moveButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#34C6CE")));
            // Re-enable normal marker click listener
            setupMarkerClickListener();
        }
    }

    /**
     * Moves the player marker to a target location with animation.
     * This method:
     * 1. Creates a smooth animation from current to target position
     * 2. Updates the collection radius circle position
     * 3. Centers the camera on the player's new position
     *
     * @param target The target location to move to
     */
    void movePlayerTo(LatLng target) {
        LatLng start = playerMarker.getPosition();
        
        ValueAnimator animator = ValueAnimator.ofFloat(0, 1);
        animator.setDuration(1000); // 1 second animation
        animator.setInterpolator(new LinearInterpolator());
        
        animator.addUpdateListener(animation -> {
            float fraction = animation.getAnimatedFraction();
            double lat = start.latitude + (target.latitude - start.latitude) * fraction;
            double lng = start.longitude + (target.longitude - start.longitude) * fraction;
            
            LatLng newPosition = new LatLng(lat, lng);
            playerMarker.setPosition(newPosition);
            
            // Update collection radius circle position
            if (collectionRadiusCircle != null) {
                collectionRadiusCircle.setCenter(newPosition);
            }
            
            // Update camera to follow player
            CameraPosition cameraPosition = new CameraPosition.Builder()
                .target(newPosition)
                .zoom(mMap.getCameraPosition().zoom)
                .build();
            mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));
        });
        
        animator.start();
    }

    /**
     * Sets up the marker click listener for card collection.
     * When a marker is clicked:
     * 1. Checks if the card is within collection range
     * 2. Attempts to collect the card if in range
     * 3. Shows appropriate feedback messages
     */
    private void setupMarkerClickListener() {
        mMap.setOnMarkerClickListener(marker -> {
            Log.d("Card Collection", "Marker clicked");
            CardData cardData = markerCardMap.get(marker);
            if (cardData != null) {
                Log.d("Card Collection", "Found card data for marker, collected: " + cardData.isCollected());
                if (!cardData.isCollected()) {
                    if (isWithinCollectionRange(marker.getPosition(), playerMarker.getPosition())) {
                        Log.d("Card Collection", "Card is within collection range, attempting to collect");
                        collectCard(cardData, marker);
                    } else {
                        Log.d("Card Collection", "Card is not within collection range");
                        Toast.makeText(this, "You're too far from the card!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
            return true;
        });
    }

    /**
     * Gets the current count of unique cards collected by the user.
     *
     * @return The number of unique cards collected
     */
    public int getCardsCollectedCount() {
        if (cardAdapter != null) {
            return cardAdapter.getUniqueCardCount();
        }
        return 0;
    }

    /**
     * Sets the number of cards collected by the user.
     *
     * @param cardsCollectedCount The new count of collected cards
     */
    public void setCardsCollectedCount(int cardsCollectedCount) {
        this.cardsCollectedCount = cardsCollectedCount;
    }

    /**
     * Inner class representing card data for markers on the map.
     * Stores information about a card's ID, rarity, collection status, and location.
     */
    static class CardData {
        private final int cardId;
        private final char rarity;
        private final String cardName;
        private boolean collected;
        private LatLng location;
        private boolean isShiny;
        private boolean isPremium;

        CardData(int cardId, char rarity, String cardName) {
            this.cardId = cardId;
            this.rarity = rarity;
            this.cardName = cardName;
            this.collected = false;
            this.isShiny = false;
            this.isPremium = false;
        }

        int getCardId() {
            return cardId;
        }

        char getRarity() {
            return rarity;
        }

        String getName() {
            return cardName;
        }

        boolean isCollected() {
            return collected;
        }

        void setCollected(boolean collected) {
            this.collected = collected;
        }

        void setLocation(LatLng location) {
            this.location = location;
        }

        LatLng getLocation() {
            return location;
        }

        boolean isShiny() {
            return isShiny;
        }

        void setShiny(boolean shiny) {
            isShiny = shiny;
        }

        boolean isPremium() {
            return isPremium;
        }

        void setPremium(boolean premium) {
            isPremium = premium;
        }
    }

    /**
     * Loads the user's XP data from the server.
     * This method:
     * 1. Fetches current XP, XP to next level, and level
     * 2. Updates the profile UI with the new data
     * 3. Creates a new XP entry if one doesn't exist
     */
    private void loadXPData() {
        String url = "http://10.90.72.138:8080/api/xp/user/" + userId;
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        currentXP = response.getInt("currentXP");
                        xpToNextLevel = response.getInt("xpToNextLevel");
                        level = response.getInt("level");
                        updateProfileUI(username, level, getCardsCollectedCount());
                    } catch (JSONException e) {
                        Log.e("XP Load Error", "Error parsing XP data: " + e.getMessage());
                        createNewXPEntry();
                    }
                },
                error -> {
                    if (error.networkResponse != null) {
                        int statusCode = error.networkResponse.statusCode;
                        if (statusCode == 500) {
                            // Check if the error response contains the specific error message
                            try {
                                String errorBody = new String(error.networkResponse.data, "UTF-8");
                                JSONObject errorJson = new JSONObject(errorBody);
                                if (errorJson.has("error") && errorJson.getString("error").equals("Internal Server Error")) {
                                    createNewXPEntry();
                                    return;
                                }
                            } catch (Exception e) {
                                Log.e("XP Load Error", "Error parsing error response: " + e.getMessage());
                            }
                        }
                    }
                    Log.e("XP Load Error", "Error loading XP data: " + error.getMessage());
                    Toast.makeText(this, "Error loading XP data", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Creates a new XP entry for the user on the server.
     * This is called when the user doesn't have an existing XP record.
     */
    private void createNewXPEntry() {
        String url = "http://10.90.72.138:8080/api/xp/user/" + userId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                null,
                response -> {
                    try {
                        currentXP = response.getInt("currentXP");
                        xpToNextLevel = response.getInt("xpToNextLevel");
                        level = response.getInt("level");
                        updateProfileUI(username, level, getCardsCollectedCount());
                    } catch (JSONException e) {
                        Log.e("XP Create Error", "Error parsing XP response: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e("XP Create Error", "Error creating XP entry: " + error.getMessage());
                    Toast.makeText(this, "Error creating XP entry", Toast.LENGTH_SHORT).show();
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Increases the user's XP when they collect a card.
     * This method:
     * 1. Verifies the collector is the current user
     * 2. Updates local XP values
     * 3. Checks for level up
     * 4. Updates the server with new XP values
     *
     * @param collectorId The ID of the user who collected the card
     */
    private void increaseXP(int collectorId) {
        Log.d("XP Update", "Starting increaseXP for collectorId: " + collectorId + ", current userId: " + userId);
        
        // Only proceed if the collector is the current user
        if (collectorId != userId) {
            Log.d("XP Update", "Skipping XP update - collector is not current user");
            return;
        }

        Log.d("XP Update", "Current values - XP: " + currentXP + ", Next Level: " + xpToNextLevel + ", Level: " + level);
        currentXP += 25;
        Toast.makeText(this, "Xp + 25!", Toast.LENGTH_SHORT).show();
        Log.d("XP Update", "After increase - XP: " + currentXP + ", Next Level: " + xpToNextLevel + ", Level: " + level);
        checkForLevelUp();
        updateXPOnServer();
    }

    /**
     * Checks if the user has enough XP to level up.
     * If so, calls levelUp() to handle the level increase.
     */
    private void checkForLevelUp() {
        if (currentXP >= xpToNextLevel) {
            levelUp();
        }
    }

    /**
     * Handles the level up process.
     * This method:
     * 1. Increases the user's level
     * 2. Adjusts XP values
     * 3. Updates the server
     * 4. Shows a level up notification
     */
    private void levelUp() {
        level++;
        currentXP = currentXP - xpToNextLevel;
        xpToNextLevel = (int) (xpToNextLevel * 1.5); // Increase XP needed for next level by 50%
        updateXPOnServer();
        showLevelUpToast();
    }

    /**
     * Updates the user's XP data on the server.
     * This method:
     * 1. Sends current XP, XP to next level, and level to server
     * 2. Updates local values with server response
     * 3. Updates the profile UI
     * 4. Handles any errors that occur
     */
    private void updateXPOnServer() {
        Log.d("XP Update", "Starting updateXPOnServer for userId: " + userId);
        String url = String.format("http://10.90.72.138:8080/api/xp/user/%d?currentXP=%d&xpToNextLevel=%d&level=%d",
                userId, currentXP, xpToNextLevel, level);

        Log.d("XP Update", "Sending update to server: " + url);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                null,
                response -> {
                    Log.d("XP Update", "Received server response for userId: " + userId);
                    try {
                        int newCurrentXP = response.getInt("currentXP");
                        int newXpToNextLevel = response.getInt("xpToNextLevel");
                        int newLevel = response.getInt("level");

                        Log.d("XP Update", "Server response - Current: " + newCurrentXP + 
                                ", Next Level: " + newXpToNextLevel + 
                                ", Level: " + newLevel);

                        // Update local values from server response
                        currentXP = newCurrentXP;
                        xpToNextLevel = newXpToNextLevel;
                        level = newLevel;
                        
                        updateProfileUI(username, level, getCardsCollectedCount());
                        // Toast.makeText(this, "XP Updated Successfully!", Toast.LENGTH_SHORT).show();
                        Log.d("XP Update", "Updated local values from server for userId: " + userId);
                    } catch (JSONException e) {
                        Log.e("XP Update Error", "Error parsing XP response: " + e.getMessage());
                        Toast.makeText(this, "Error updating XP: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("XP Update Error", "Error updating XP for userId " + userId + ": " + error.getMessage());
                    if (error.networkResponse != null) {
                        try {
                            String errorBody = new String(error.networkResponse.data, "UTF-8");
                            Log.e("XP Update Error", "Server error response: " + errorBody);
                            Toast.makeText(this, "Error updating XP: " + errorBody, Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            Log.e("XP Update Error", "Error parsing error response: " + e.getMessage());
                            Toast.makeText(this, "Error updating XP", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e("XP Update Error", "Network error: " + error.getMessage());
                        Toast.makeText(this, "Error updating XP: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
        );

        // Set retry policy with more aggressive settings
        request.setRetryPolicy(new DefaultRetryPolicy(
                10000, // 10 seconds timeout
                3, // 3 retries
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        Log.d("XP Update", "Adding request to queue for userId: " + userId);
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Shows a toast message when the user levels up.
     * Displays the new level number to the user.
     */
    private void showLevelUpToast() {
        runOnUiThread(() -> {
            Toast.makeText(this, "Level Up! You are now level " + level, Toast.LENGTH_LONG).show();
        });
    }

    /**
     * Loads the user's premium status from the server.
     */
    private void loadPremiumStatus() {
        String url = "http://10.90.72.138:8080/api/accounts/" + userId;
        JsonObjectRequest request = new JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            response -> {
                try {
                    isPremium = response.getBoolean("vip");
                    updatePremiumStatusUI();
                    if (mMap != null) { // Only update circle if map is initialized
                        updateCollectionRadiusCircle();
                    }
                } catch (JSONException e) {
                    Log.e("Premium Status", "Error parsing premium status: " + e.getMessage());
                }
            },
            error -> Log.e("Premium Status", "Error loading premium status: " + error.getMessage())
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Updates the premium status FAB appearance based on current status.
     */
    private void updatePremiumStatusUI() {
        int color = isPremium ? Color.parseColor("#4caf50") : Color.parseColor("#f44336");
        premiumStatusFab.setBackgroundTintList(ColorStateList.valueOf(color));
    }

    /**
     * Shows the premium status dialog.
     */
    private void showPremiumStatusDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_premium_status, null);
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        AlertDialog dialog = builder.setView(dialogView).create();
        
        // Make dialog background semi-transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setDimAmount(0.8f);
        }

        // Get dialog views
        TextView premiumTitle = dialogView.findViewById(R.id.premiumTitle);
        TextView premiumMessage = dialogView.findViewById(R.id.premiumMessage);
        MaterialButton actionButton = dialogView.findViewById(R.id.actionButton);
        MaterialButton cancelButton = dialogView.findViewById(R.id.cancelButton);

        // Set dialog content based on current premium status
        if (isPremium) {
            premiumTitle.setText("Premium Active");
            premiumMessage.setText("You are currently enjoying premium benefits. Would you like to remove your premium status?");
            actionButton.setText("Remove Premium");
            actionButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#f44336"))); // Red color
        } else {
            premiumTitle.setText("Upgrade to Premium");
            premiumMessage.setText("Get access to exclusive features and benefits with a premium account!");
            actionButton.setText("Upgrade Now");
            actionButton.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4caf50"))); // Green color
        }

        // Set up button clicks
        cancelButton.setOnClickListener(v -> dialog.dismiss());
        actionButton.setOnClickListener(v -> {
            togglePremiumStatus();
            dialog.dismiss();
        });

        dialog.show();
    }

    /**
     * Toggles the user's premium status.
     */
    private void togglePremiumStatus() {
        String url = "http://10.90.72.138:8080/api/accounts/" + userId + "/VIP/" + (!isPremium);
        
        JsonObjectRequest request = new JsonObjectRequest(
            Request.Method.PUT,
            url,
            null,
            response -> {
                isPremium = !isPremium;
                updatePremiumStatusUI();
                updateCollectionRadiusCircle(); // Update collection radius when premium status changes
                String message = isPremium ? "You are now a Premium user!" : "Premium status removed.";
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            },
            error -> {
                Log.e("Premium Status", "Error updating premium status: " + error.getMessage());
                Toast.makeText(this, "Error updating premium status", Toast.LENGTH_SHORT).show();
            }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    /**
     * Test helper method to simulate XP increase.
     * This method is only used for testing purposes.
     */
    public void simulateXPIncrease() {
        increaseXP(userId);
    }

    /**
     * Test helper method to simulate card collection.
     * This method is only used for testing purposes.
     */
    public void simulateCardCollection() {
        // Create a test card at Memorial Union location
        LatLng cardLocation = MEMORIAL_UNION;
        CardData testCard = new CardData(1, 'C', "Test Card");
        testCard.setLocation(cardLocation);
        
        // Create a test marker
        MarkerOptions markerOptions = new MarkerOptions()
            .position(cardLocation)
            .icon(vectorToBitmap(R.drawable.marker_uncollected, Color.YELLOW))
            .anchor(0.5f, 0.5f);
            
        Marker testMarker = mMap.addMarker(markerOptions);
        markerCardMap.put(testMarker, testCard);
        
        // Simulate collecting the card
        collectCard(testCard, testMarker);
    }
}