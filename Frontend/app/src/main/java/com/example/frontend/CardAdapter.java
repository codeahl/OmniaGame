package com.example.frontend;

import android.content.Context;
import android.graphics.Color;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter class for displaying cards in a RecyclerView.
 * This adapter:
 * 1. Manages the display of card items with their images and attributes
 * 2. Handles card filtering and sorting
 * 3. Tracks duplicate cards and displays count
 * 4. Applies color coding based on card rarity
 */
public class CardAdapter extends RecyclerView.Adapter<CardAdapter.CardViewHolder> {
    /** List of all unique cards */
    private List<Card> cards;
    /** List of cards after applying filters */
    private List<Card> filteredCards;
    /** Map tracking the count of duplicate cards */
    private Map<String, Integer> cardCounts;
    /** Application context for resource access */
    private final Context context;
    private OnCardClickListener listener;

    public interface OnCardClickListener {
        void onCardClick(Card card);
    }

    /**
     * Constructs a new CardAdapter with empty lists and maps.
     *
     * @param context The application context for resource access
     */
    public CardAdapter(Context context, OnCardClickListener listener) {
        this.context = context;
        this.cards = new ArrayList<>();
        this.filteredCards = new ArrayList<>();
        this.cardCounts = new HashMap<>();
        this.listener = listener;
    }

    /**
     * Creates a new ViewHolder for a card item.
     * This method inflates the card item layout and returns a new CardViewHolder.
     *
     * @param parent The ViewGroup into which the new View will be added
     * @param viewType The view type of the new View
     * @return A new CardViewHolder that holds the inflated view
     */
    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_card, parent, false);
        return new CardViewHolder(view);
    }

    /**
     * Binds card data to a ViewHolder.
     * This method:
     * 1. Sets card name, health, dex, and rarity
     * 2. Loads the appropriate card image
     * 3. Applies color coding based on rarity
     * 4. Shows special indicators for shiny and premium cards
     * 5. Shows duplicate count if applicable
     *
     * @param holder The ViewHolder to bind data to
     * @param position The position of the item in the filtered list
     */
    @Override
    public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
        Card card = filteredCards.get(position);
        holder.bind(card);
    }

    /**
     * Returns the total number of items in the filtered list.
     *
     * @return The number of items in the filtered list
     */
    @Override
    public int getItemCount() {
        return filteredCards.size();
    }

    /**
     * Updates the adapter with a new list of cards.
     * This method:
     * 1. Counts duplicates and stores unique cards
     * 2. Sorts cards by dex number
     * 3. Updates the filtered list
     * 4. Notifies the adapter of data changes
     *
     * @param newCards The new list of cards to display
     */
    public void updateCards(List<Card> newCards) {
        this.cards = new ArrayList<>();
        this.cardCounts.clear();
        
        // Count duplicates and store unique cards
        for (Card card : newCards) {
            Integer currentCount = cardCounts.get(card.getName());
            cardCounts.put(card.getName(), (currentCount == null ? 0 : currentCount) + 1);
            if (cardCounts.get(card.getName()) == 1) {
                this.cards.add(card);
            }
        }
        
        // Sort cards by dex number
        Collections.sort(this.cards, new Comparator<Card>() {
            @Override
            public int compare(Card card1, Card card2) {
                return Integer.compare(card1.getDex(), card2.getDex());
            }
        });
        
        this.filteredCards = new ArrayList<>(this.cards);
        notifyDataSetChanged();
    }

    /**
     * Filters the card list based on a search query.
     * The filter matches against card names and rarity.
     * Case-insensitive matching is used.
     *
     * @param query The search string to filter cards by
     */
    public void filter(String query) {
        filteredCards.clear();
        if (query.isEmpty()) {
            filteredCards.addAll(cards);
        } else {
            query = query.toLowerCase();
            for (Card card : cards) {
                if (card.getName().toLowerCase().contains(query) ||
                    String.valueOf(card.getRarity()).toLowerCase().contains(query)) {
                    filteredCards.add(card);
                }
            }
        }
        notifyDataSetChanged();
    }

    /**
     * Returns the count of unique cards in the collection.
     * This count excludes duplicates.
     *
     * @return The number of unique cards
     */
    public int getUniqueCardCount() {
        return cards.size();  // Since 'cards' list already contains only unique cards
    }

    /**
     * Sorts the filtered cards by their dex number.
     */
    public void sortByDex() {
        Collections.sort(filteredCards, new Comparator<Card>() {
            @Override
            public int compare(Card card1, Card card2) {
                return Integer.compare(card1.getDex(), card2.getDex());
            }
        });
        notifyDataSetChanged();
    }

    /**
     * ViewHolder class for card items in the RecyclerView.
     * Holds references to all views in the card item layout.
     */
    class CardViewHolder extends RecyclerView.ViewHolder {
        /** ImageView for displaying the card's artwork */
        ImageView cardImage;
        /** TextView for displaying the card's name */
        TextView cardName;
        /** TextView for displaying the card's health value */
        TextView cardHealth;
        /** TextView for displaying the card's rarity */
        TextView cardRarity;
        /** TextView for displaying the card's dex number */
        TextView cardDex;
        /** TextView for displaying the count of duplicate cards */
        TextView cardCount;
        /** View for displaying the shiny indicator */
        View shinyIndicator;
        /** View for displaying the premium indicator */
        View premiumIndicator;

        /**
         * Constructs a new CardViewHolder and initializes view references.
         *
         * @param itemView The inflated view for the card item
         */
        CardViewHolder(View itemView) {
            super(itemView);
            cardImage = itemView.findViewById(R.id.cardImage);
            cardName = itemView.findViewById(R.id.cardName);
            cardHealth = itemView.findViewById(R.id.cardHealth);
            cardRarity = itemView.findViewById(R.id.cardRarity);
            cardDex = itemView.findViewById(R.id.cardDex);
            cardCount = itemView.findViewById(R.id.cardCount);
            shinyIndicator = itemView.findViewById(R.id.shinyIndicator);
            premiumIndicator = itemView.findViewById(R.id.premiumIndicator);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onCardClick(filteredCards.get(position));
                }
            });
        }

        void bind(Card card) {
            cardName.setText(card.getName());
            cardHealth.setText("Health: " + card.getHealth());
            cardDex.setText("Dex: " + card.getDex());
            cardRarity.setText("Rarity: " + card.getRarity());
            
            // Load card image based on dex number
            try {
                String imageName = "art" + String.format("%03d", card.getDex()); // Format dex number with leading zeros and add 'art' prefix
                int imageResId = context.getResources().getIdentifier(
                    imageName, 
                    "drawable",
                    context.getPackageName()
                );
                
                if (imageResId != 0) {
                    cardImage.setImageResource(imageResId);
                } else {
                    // Fallback to placeholder if image not found
                    cardImage.setImageResource(R.drawable.card_placeholder);
                }
            } catch (Exception e) {
                // If anything goes wrong, use the placeholder
                cardImage.setImageResource(R.drawable.card_placeholder);
            }
            
            // Color code the card based on rarity
            int backgroundColor;
            switch(card.getRarity()) {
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
            itemView.setBackgroundTintList(ColorStateList.valueOf(backgroundColor));

            // Show special indicators for shiny and premium cards
            if (card.isShiny()) {
                shinyIndicator.setVisibility(View.VISIBLE);
            } else {
                shinyIndicator.setVisibility(View.GONE);
            }

            if (card.isPremium()) {
                premiumIndicator.setVisibility(View.VISIBLE);
            } else {
                premiumIndicator.setVisibility(View.GONE);
            }

            // Set the counter if there are duplicates
            Integer count = cardCounts.get(card.getName());
            if (count == null) count = 1;
            if (count > 1) {
                cardCount.setVisibility(View.VISIBLE);
                cardCount.setText(String.valueOf(count));
            } else {
                cardCount.setVisibility(View.GONE);
            }

            // If card is premium, hide text fields and adjust image
            if (card.isPremium()) {
                cardName.setVisibility(View.GONE);
                cardDex.setVisibility(View.GONE);
                cardRarity.setVisibility(View.GONE);
                cardImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
            } else {
                cardName.setVisibility(View.VISIBLE);
                cardDex.setVisibility(View.VISIBLE);
                cardRarity.setVisibility(View.VISIBLE);
                cardImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
            }
        }
    }
} 