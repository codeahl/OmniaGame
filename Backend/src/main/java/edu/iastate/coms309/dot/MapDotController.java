package edu.iastate.coms309.dot;
import edu.iastate.coms309.account.Account;
import edu.iastate.coms309.account.AccountRepository;
import edu.iastate.coms309.card.Card;
import edu.iastate.coms309.card.CardRepository;
import edu.iastate.coms309.usercard.UserCard;
import edu.iastate.coms309.usercard.UserCardRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Random;

import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/api/dots")
public class MapDotController {

    @Autowired
    private DotRepository dotRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserCardRepository userCardRepository;

    @Autowired
    private CardRepository cardRepository;

    @Operation(summary = "Returns all dots")
    @GetMapping
    public List<MapDot> getAllDots() {
        return dotRepository.findAll();
    }

    @Operation(summary = "Returns dot based on Id")
    @GetMapping("/{id}")
    public MapDot getDot(@PathVariable Long id) {
        return dotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dot not found"));
    }

    @Operation(summary = "Returns card held by dot")
    @GetMapping("/{id}/card")
    public Card getDotCard(@PathVariable Long id) {
        MapDot dot = dotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dot not found"));
        Card card = cardRepository.findByDex(dot.getCard())
                .orElseThrow(() -> new RuntimeException("Card not found"));
        return card;
    }

    @Operation(summary = "Places dot on map longitude and latitude")
    @PostMapping("/{longitude}/{latitude}")
    public MapDot createCard(@PathVariable double longitude, @PathVariable double latitude) {
        MapDot newDot = new MapDot();
        newDot.setLatitude(latitude);
        newDot.setLongitude(longitude);
        Random rand = new Random();
        int cardOdds = rand.nextInt(50);
        if (cardOdds < 29)  {        /// Common
            int choiceOfCard = rand.nextInt(50) + 1;
            newDot.setAvailableTrue();
            newDot.setRarity('C');
            Card card = cardRepository.findByDex(choiceOfCard)
                    .orElseThrow(() -> new RuntimeException("Card not found"));
            newDot.setCard(card.getDex());
        }
        else if (cardOdds < 42) {      /// Uncommon
            int choiceOfCard = rand.nextInt(25) + 51;
            newDot.setAvailableTrue();
            newDot.setRarity('U');
            Card card = cardRepository.findByDex(choiceOfCard)
                    .orElseThrow(() -> new RuntimeException("Card not found"));
            newDot.setCard(card.getDex());
        }
        else if (cardOdds < 49) {     /// Rare
            int choiceOfCard = rand.nextInt(20) + 76;
            newDot.setAvailableTrue();
            newDot.setRarity('R');
            Card card = cardRepository.findByDex(choiceOfCard)
                    .orElseThrow(() -> new RuntimeException("Card not found"));
            newDot.setCard(card.getDex());
        }
        else {                  /// Legendary
            int choiceOfCard = rand.nextInt(5) + 96;
            newDot.setAvailableTrue();
            newDot.setRarity('L');
            Card card = cardRepository.findByDex(choiceOfCard)
                    .orElseThrow(() -> new RuntimeException("Card not found"));
            newDot.setCard(card.getDex());
        }
        dotRepository.save(newDot);
        return newDot;
    }

    @Operation(summary = "Unlocks dot for user")
    @PutMapping("/{dotID}/{accountID}")
    public UserCard unlockDot(@PathVariable Long dotID, @PathVariable Long accountID) {
        MapDot dot = dotRepository.findById(dotID)
                .orElseThrow(() -> new RuntimeException("Dot not found"));
        Account account = accountRepository.findById(accountID)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        Card card = cardRepository.findByDex(dot.getCard())
                .orElseThrow(() -> new RuntimeException("Card not found"));
        UserCard userCard = new UserCard();
        userCard.setAccount(account);
        userCard.setCard(card);
        userCardRepository.save(userCard);
        return userCard;
    }

    @Operation(summary = "Deletes dot based on Id")
    @DeleteMapping("/{id}")
    public void deleteCard(@PathVariable Long id) {
        MapDot dot = dotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dot not found"));
        dotRepository.delete(dot);
    }




}
