package edu.iastate.coms309.xp;

import edu.iastate.coms309.account.Account;
import edu.iastate.coms309.account.AccountRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/xp")
public class XpController {

    @Autowired
    private XpRepository xpRepository;

    @Autowired
    private AccountRepository accountRepository;


    @Operation(summary = "Returns xp held by an account")
    @GetMapping("/user/{userId}")
    public ResponseEntity<XP> getXp(@PathVariable Long userId) {

        Account user = accountRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));


        XP xp = xpRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("XP data not found for user"));

        return ResponseEntity.ok(xp);
    }

    @Operation(summary = "Creates new XP for user")
    @PostMapping("/user/{userId}")
    public ResponseEntity<XP> createXp(
            @PathVariable Long userId
    ) {
        Account user = accountRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        XP xp = new XP(user, 0, 50, 1);


        XP newXpUser = xpRepository.save(xp);
        return ResponseEntity.ok(newXpUser);
    }

    // Update all XP fields at once
    @Operation(summary = "Updates all xp fields")
    @PutMapping("/user/{userId}")
    public ResponseEntity<XP> updateXp(
            @PathVariable Long userId,
            @RequestParam int currentXP,
            @RequestParam int xpToNextLevel,
            @RequestParam int level
    ) {
        Account user = accountRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        XP xp = xpRepository.findByUser(user)
                .orElse(new XP(user, 0, 0, 1)); // Default values if new

        xp.setCurrentXP(currentXP);
        xp.setXpToNextLevel(xpToNextLevel);
        xp.setLevel(level);

        XP updatedXp = xpRepository.save(xp);
        return ResponseEntity.ok(updatedXp);
    }
}