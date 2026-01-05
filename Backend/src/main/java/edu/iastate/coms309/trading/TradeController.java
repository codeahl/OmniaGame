package edu.iastate.coms309.trading;

import edu.iastate.coms309.account.Account;
import edu.iastate.coms309.account.AccountRepository;
import edu.iastate.coms309.usercard.UserCard;
import edu.iastate.coms309.usercard.UserCardRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trades")
public class TradeController {

    @Autowired
    private TradeRepository tradeRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private UserCardRepository userCardRepository;

    @GetMapping("/{tradeId}")
    public ResponseEntity<?> getTradeById(@PathVariable Long tradeId) {
        // Find the trade by ID
        return tradeRepository.findById(tradeId)
                .map(trade -> ResponseEntity.ok(trade))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get all trades for a user (both initiated and received)")
    @GetMapping("/user/{userId}")
    public List<Trade> getTradesByUser(@PathVariable Long userId) {
        Account user = accountRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return tradeRepository.findByUser1OrUser2(user, user);
    }

    @Operation(summary = "Get pending trades where user needs to respond")
    @GetMapping("/pending/{userId}")
    public List<Trade> getPendingTrades(@PathVariable Long userId) {
        Account user = accountRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return tradeRepository.findByUser2AndStatus(user, Trade.TradeStatus.PENDING);
    }

    @PostMapping
    public Trade createTrade(@RequestBody TradeRequest request) {
        Account user1 = accountRepository.findById(request.getUser1Id())
                .orElseThrow(() -> new RuntimeException("User1 not found"));
        Account user2 = accountRepository.findById(request.getUser2Id())
                .orElseThrow(() -> new RuntimeException("User2 not found"));

        Trade trade = new Trade();
        trade.setUser1(user1);
        trade.setUser2(user2);
        trade.setStatus(Trade.TradeStatus.PENDING);

        if (request.getUser1CardId() != null) {
            List<UserCard> candidates;

            if (request.getUser1Shiny() != null && request.getUser1Premium() != null) {
                // Both shiny and premium
                candidates = userCardRepository.findByAccountAndCardIdAndShinyAndPremium(
                        user1.getId(),
                        request.getUser1CardId(),
                        request.getUser1Shiny(),
                        request.getUser1Premium());
            }
            else if (request.getUser1Shiny() != null) {
                // Only shiny
                candidates = userCardRepository.findByAccountAndCardIdAndShiny(
                        user1.getId(),
                        request.getUser1CardId(),
                        request.getUser1Shiny());
            }
            else if (request.getUser1Premium() != null) {
                // Only premium
                candidates = userCardRepository.findByAccountAndCardIdAndPremium(
                        user1.getId(),
                        request.getUser1CardId(),
                        request.getUser1Premium());
            }
            else {
                // No special things
                candidates = userCardRepository.findByAccountAndCardId(user1.getId(), request.getUser1CardId());
            }

            if (candidates.isEmpty()) {
                throw new RuntimeException("No matching cards found with specified properties");
            }
            trade.setUser1Card(candidates.get(0));
        }


        return tradeRepository.save(trade);
    }

    @Operation(summary = "Add/update user1's offered card with premium/shiny filters")
    @PutMapping("/{tradeId}/user1/card/{cardId}")
    public Trade updateUser1Card(
            @PathVariable Long tradeId,
            @PathVariable Long cardId,
            @RequestParam(required = false) Boolean premium,
            @RequestParam(required = false) Boolean shiny) {

        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));

        if (trade.getStatus() != Trade.TradeStatus.PENDING) {
            throw new RuntimeException("Trade is not in pending state");
        }

        List<UserCard> candidates;

        if (shiny != null && premium != null) {
            candidates = userCardRepository.findByAccountAndCardIdAndShinyAndPremium(
                    trade.getUser1().getId(),
                    cardId,
                    shiny,
                    premium);
        }
        else if (shiny != null) {
            candidates = userCardRepository.findByAccountAndCardIdAndShiny(
                    trade.getUser1().getId(),
                    cardId,
                    shiny);
        }
        else if (premium != null) {
            candidates = userCardRepository.findByAccountAndCardIdAndPremium(
                    trade.getUser1().getId(),
                    cardId,
                    premium);
        }
        else {
            candidates = userCardRepository.findByAccountAndCardId(
                    trade.getUser1().getId(),
                    cardId);
        }

        if (candidates.isEmpty()) {
            throw new RuntimeException("No matching cards found with specified properties");
        }

        trade.setUser1Card(candidates.get(0));
        return tradeRepository.save(trade);
    }

    @Operation(summary = "Add/update user2's offered card with premium/shiny filters")
    @PutMapping("/{tradeId}/user2/card/{cardId}")
    public Trade updateUser2Card(
            @PathVariable Long tradeId,
            @PathVariable Long cardId,
            @RequestParam(required = false) Boolean premium,
            @RequestParam(required = false) Boolean shiny) {

        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));

        if (trade.getStatus() != Trade.TradeStatus.PENDING) {
            throw new RuntimeException("Trade is not in pending state");
        }

        List<UserCard> candidates;

        if (shiny != null && premium != null) {
            candidates = userCardRepository.findByAccountAndCardIdAndShinyAndPremium(
                    trade.getUser2().getId(),
                    cardId,
                    shiny,
                    premium);
        }
        else if (shiny != null) {
            candidates = userCardRepository.findByAccountAndCardIdAndShiny(
                    trade.getUser2().getId(),
                    cardId,
                    shiny);
        }
        else if (premium != null) {
            candidates = userCardRepository.findByAccountAndCardIdAndPremium(
                    trade.getUser2().getId(),
                    cardId,
                    premium);
        }
        else {
            candidates = userCardRepository.findByAccountAndCardId(
                    trade.getUser2().getId(),
                    cardId);
        }

        if (candidates.isEmpty()) {
            throw new RuntimeException("No matching cards found with specified properties");
        }

        trade.setUser2Card(candidates.get(0));
        return tradeRepository.save(trade);
    }

    @Operation(summary = "User1 accepts the trade")
    @PutMapping("/{tradeId}/user1/accept")
    public Trade user1Accept(@PathVariable Long tradeId) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));

        if (trade.getUser1Card() == null || trade.getUser2Card() == null) {
            throw new RuntimeException("Both users must offer cards before accepting");
        }

        if (trade.getStatus() == Trade.TradeStatus.USER2_ACCEPTED) {
            // Both have accepted, complete the trade
            completeTrade(trade);
            trade.setStatus(Trade.TradeStatus.COMPLETED);
        } else {
            trade.setStatus(Trade.TradeStatus.USER1_ACCEPTED);
        }

        return tradeRepository.save(trade);
    }

    @Operation(summary = "User2 accepts the trade")
    @PutMapping("/{tradeId}/user2/accept")
    public Trade user2Accept(@PathVariable Long tradeId) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));

        if (trade.getUser1Card() == null || trade.getUser2Card() == null) {
            throw new RuntimeException("Both users must offer cards before accepting");
        }

        if (trade.getStatus() == Trade.TradeStatus.USER1_ACCEPTED) {
            // Both have accepted, complete the trade
            completeTrade(trade);
            trade.setStatus(Trade.TradeStatus.COMPLETED);
        } else {
            trade.setStatus(Trade.TradeStatus.USER2_ACCEPTED);
        }

        return tradeRepository.save(trade);
    }

    @Operation(summary = "Reject a trade")
    @PutMapping("/{tradeId}/reject")
    public Trade rejectTrade(@PathVariable Long tradeId) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));

        trade.setStatus(Trade.TradeStatus.REJECTED);
        return tradeRepository.save(trade);
    }

    @Operation(summary = "Cancel a trade")
    @PutMapping("/{tradeId}/cancel")
    public Trade cancelTrade(@PathVariable Long tradeId) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));

        trade.setStatus(Trade.TradeStatus.CANCELLED);
        return tradeRepository.save(trade);
    }

    @Operation(summary = "Delete a trade")
    @DeleteMapping("/{tradeId}")
    public void deleteTrade(@PathVariable Long tradeId) {
        tradeRepository.deleteById(tradeId);
    }

    private void completeTrade(Trade trade) {
        UserCard user1Card = userCardRepository.findById(trade.getUser1Card().getId())
                .orElseThrow(() -> new RuntimeException("User1's card not found"));
        UserCard user2Card = userCardRepository.findById(trade.getUser2Card().getId())
                .orElseThrow(() -> new RuntimeException("User2's card not found"));

        Account user1 = accountRepository.findById(trade.getUser1().getId())
                .orElseThrow(() -> new RuntimeException("User1 not found"));
        Account user2 = accountRepository.findById(trade.getUser2().getId())
                .orElseThrow(() -> new RuntimeException("User2 not found"));

        // Change ownership
        user1Card.setAccount(user2);
        user2Card.setAccount(user1);


        userCardRepository.save(user1Card);
        userCardRepository.save(user2Card);

        // Refresh the account collections
        user1 = accountRepository.findById(user1.getId()).get();
        user2 = accountRepository.findById(user2.getId()).get();
    }
}

class TradeRequest {
    private Long user1Id;
    private Long user2Id;
    private Long user1CardId;
    private Boolean user1Premium;
    private Boolean user1Shiny;

    // Getters and Setters
    public Long getUser1Id() {
        return user1Id;
    }

    public Long getUser2Id() {
        return user2Id;
    }

    public Long getUser1CardId() {
        return user1CardId;
    }

    public Boolean getUser1Premium() {
        return user1Premium;
    }

    public Boolean getUser1Shiny() {
        return user1Shiny;
    }
}