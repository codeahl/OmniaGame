package edu.iastate.coms309.card;

import edu.iastate.coms309.usercard.UserCard;
import edu.iastate.coms309.usercard.UserCardRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private UserCardRepository userCardRepository;

    @Operation(summary = "Returns all cards")
    @GetMapping
    public List<Card> getAllCards() {
        return cardRepository.findAll();
    }

    @Operation(summary = "Returns card based on card id")
    @GetMapping("/{id}")
    public Card getCard(@PathVariable Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Card not found"));
    }

    @Operation(summary = "Returns all accounts with specific card")
    @GetMapping("/{id}/accounts")
    public List<UserCard> getAccountsByCard(@PathVariable Long id) {
        return userCardRepository.findByCardId(id);
    }

    @Operation(summary = "Creates a card")
    @PostMapping
    public Card createCard(@RequestBody Card card) {
        if (card == null) {
            throw new RuntimeException("No Card Entered");
        }
        cardRepository.save(card);
        return card;
    }

    @Operation(summary = "Updates a card based on id")
    @PutMapping("/{id}")
    public Card updateCard(@PathVariable Long id, @RequestBody Card request) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Card not found"));
        card.setDex(request.getDex());
        card.setHealth(request.getHealth());
        card.setName(request.getName());
        card.setRarity(request.getRarity());
        cardRepository.save(card);
        return card;
    }

    @Operation(summary = "Deletes a card based on id")
    @DeleteMapping("/{id}")
    public void deleteCard(@PathVariable Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Card not found"));
        cardRepository.delete(card);
    }

    @Operation(summary = "Searches for card based on name")
    @GetMapping("/search")
    public List<Card> searchCards(
            @RequestParam String name,
            @RequestParam(required = false, defaultValue = "asc") String order) {

        Sort sort = order.equalsIgnoreCase("desc")
                ? Sort.by(Sort.Order.desc("name"))
                : Sort.by(Sort.Order.asc("name"));

        List<Card> cards = cardRepository.findByNameLike(name);
        cards.sort(sort.getOrderFor("name").isDescending() ?
                (c1, c2) -> c2.getName().compareToIgnoreCase(c1.getName()) :
                (c1, c2) -> c1.getName().compareToIgnoreCase(c2.getName()));

        return cards;
    }

    @Operation(summary = "Returns all cards in alphabetical order")
    @GetMapping("/sorted")
    public List<Card> getSortedCards(@RequestParam(required = false, defaultValue = "asc") String order) {
        Sort sort = order.equalsIgnoreCase("desc")
                ? Sort.by(Sort.Order.desc("name"))
                : Sort.by(Sort.Order.asc("name"));

        return cardRepository.findAll(sort);
    }
}