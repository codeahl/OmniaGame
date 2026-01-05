package edu.iastate.coms309.usercard;

import edu.iastate.coms309.account.Account;
import edu.iastate.coms309.account.AccountRepository;
import edu.iastate.coms309.card.Card;
import edu.iastate.coms309.card.CardRepository;
import edu.iastate.coms309.displaycards.DisplayCards;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usercards")
public class UserCardController {

    @Autowired
    private UserCardRepository userCardRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CardRepository cardRepository;

    @Operation(summary = "Returns user card")
    @GetMapping("/{cardId}")
    public UserCard getUserCard(@PathVariable Long cardId) {
        return userCardRepository.findById(cardId).orElseThrow(() -> new RuntimeException("Card not found"));
    }

    @Operation(summary = "Returns usercards held by an account")
    @GetMapping("/account/{accountId}")
    public List<UserCard> getCardsByAccount(@PathVariable Long accountId) {
        return userCardRepository.findByAccountId(accountId);
    }

    @Operation(summary = "Adds user card to an account")
    @PostMapping
    public UserCard addCardToAccount(@RequestBody Map<String, Long> request) {
        // Extract accountId and cardId from the request body
        Long accountId = request.get("accountId");
        Long cardId = request.get("cardId");

        // Fetch the account and card from the database
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        // Create a new UserCard entry
        UserCard userCard = new UserCard();
        userCard.setAccount(account);
        userCard.setCard(card);

        // Save the UserCard entry
        return userCardRepository.save(userCard);
    }

    @Operation(summary = "Decides if user card is shiny or not")
    @PutMapping("/shiny/{id}")
    public UserCard shinyTrue(@PathVariable Long id) {
        UserCard userCard = userCardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Card not found"));
        userCard.setShiny(true);
        return userCardRepository.save(userCard);
    }

    @Operation(summary = "Decides if user card is premium or not")
    @PutMapping("/premium/{id}")
    public UserCard premiumTrue(@PathVariable Long id) {
        UserCard userCard = userCardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Card not found"));
        userCard.setPremium(true);
        return userCardRepository.save(userCard);
    }

    @Operation(summary = "Deletes a user card")
    @DeleteMapping("/{id}")
    public void removeCardFromAccount(@PathVariable Long id) {
        userCardRepository.deleteById(id);
    }
}