package edu.iastate.coms309.displaycards;

import edu.iastate.coms309.account.Account;
import edu.iastate.coms309.account.AccountRepository;
import edu.iastate.coms309.card.Card;
import edu.iastate.coms309.card.CardRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/displaycards")
public class DisplayCardController {

    @Autowired
    private DisplayCardRepository displayCardRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CardRepository cardRepository;

    @Operation(summary = "Returns display card")
    @GetMapping("/{cardId}")
    public DisplayCards getDisplayCard(@PathVariable Long cardId) {
        return displayCardRepository.findById(cardId).orElseThrow(() -> new RuntimeException("Card not found"));
    }

    @Operation(summary = "Returns display cards held by an account")
    @GetMapping("/account/{accountId}")
    public List<DisplayCards> getCardsByAccount(@PathVariable Long accountId) {
        return displayCardRepository.findByAccountId(accountId);
    }

    @Operation(summary = "Adds a display card to an account")
    @PostMapping
    public DisplayCards addCardToAccount(@RequestBody Map<String, Long> request) {


        Long accountId = request.get("accountId");
        Long cardId = request.get("cardId");

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        if (account.getDisplayCards().size() > 3) {
            throw new RuntimeException("Account at max");
        }
        DisplayCards displayCard = new DisplayCards();
        displayCard.setAccount(account);
        displayCard.setCard(card);

        return displayCardRepository.save(displayCard);
    }

    @Operation(summary = "Deletes display cards from account")
    @DeleteMapping("/{id}")
    public void removeCardFromAccount(@PathVariable Long id) {
        displayCardRepository.deleteById(id);
    }
}
