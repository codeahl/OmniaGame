package edu.iastate.coms309.userfriends;

import edu.iastate.coms309.account.Account;
import edu.iastate.coms309.account.AccountRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/friends")
public class UserFriendsController {

    @Autowired
    private AccountRepository accountRepository;

    @Operation(summary = "Returns friends by account with id")
    @GetMapping("/{id}")
    public List<Account> getFriendsById(@PathVariable Long id) {
        Account account1 = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account 1 not found"));
        return account1.getFriends();
    }

    @Operation(summary = "Returns incoming requests an account has")
    @GetMapping("/incomingRequests/{id}")
    public List<Account> getIncomingRequestsById(@PathVariable Long id) {
        Account account1 = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account 1 not found"));
        return account1.getIncomingRequests();
    }

    @Operation(summary = "Returns outgoing requests an account has")
    @GetMapping("/outgoingRequests/{id}")
    public List<Account> getOutgoingRequestsById(@PathVariable Long id) {
        Account account1 = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account 1 not found"));
        return account1.getOutgoingRequests();
    }

    @Operation(summary = "Checks if two friends are accounts based on ids")
    @GetMapping("/{id}/{id2}")
    public boolean checkFriend(@PathVariable Long id, @PathVariable Long id2) {
        Account account1 = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account 1 not found"));
        Account account2 = accountRepository.findById(id2)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        return account1.getFriends().contains(account2);
    }

    @Operation(summary = "Adds friends based on ids")
    @PostMapping("/{id}/{id2}")
    public void addFriendsByAccount(@PathVariable Long id, @PathVariable Long id2) {
        Account account1 = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account 1 not found"));
        Account account2 = accountRepository.findById(id2)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        if (account1.getFriends().contains(account2)) {
            throw new RuntimeException("Already Friends");
        }
        account1.getFriends().add(account2);
        account2.getFriends().add(account1);
        accountRepository.save(account1);
        accountRepository.save(account2);
    }

    @Operation(summary = "Sends a friend request from id to id2")
    @PostMapping("/outgoingRequests/{id}/{id2}")
    public void sendFriendRequest(@PathVariable Long id, @PathVariable Long id2) {
        Account account1 = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account 1 not found"));
        Account account2 = accountRepository.findById(id2)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        if (account1.getFriends().contains(account2)) {
            throw new RuntimeException("Already Friends");
        }
        account1.getOutgoingRequests().add(account2);
        account2.getIncomingRequests().add(account1);
        accountRepository.save(account1);
        accountRepository.save(account2);
    }

    @Operation(summary = "Accepts a friend request")
    @PostMapping("/incomingRequests/{id}/{id2}")
    public void acceptFriendRequest(@PathVariable Long id, @PathVariable Long id2) {
        Account account1 = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account 1 not found"));
        Account account2 = accountRepository.findById(id2)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        if (account1.getFriends().contains(account2)) {
            throw new RuntimeException("Already Friends");
        }
        account1.getOutgoingRequests().remove(account2);
        account2.getIncomingRequests().remove(account1);
        account1.getFriends().add(account2);
        account2.getFriends().add(account1);
        accountRepository.save(account1);
        accountRepository.save(account2);
    }

    @Operation(summary = "Removes friend status")
    @DeleteMapping("/{id}/{id2}")
    public void removeFriendById(@PathVariable Long id, @PathVariable Long id2){
        Account account1 = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account 1 not found"));
        Account account2 = accountRepository.findById(id2)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        if (!account1.getFriends().contains(account2)) {
            throw new RuntimeException("Not Friends");
        }
        account1.getFriends().remove(account2);
        account2.getFriends().remove(account1);
        accountRepository.save(account1);
        accountRepository.save(account2);
    }

    @Operation(summary = "Removes outgoing friend request")
    @DeleteMapping("/outgoingRequests/{id}/{id2}")
    public void removeOutgoingFriendRequestById(@PathVariable Long id, @PathVariable Long id2){
        Account account1 = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account 1 not found"));
        Account account2 = accountRepository.findById(id2)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account1.getOutgoingRequests().remove(account2);
        account2.getIncomingRequests().remove(account1);
        accountRepository.save(account1);
        accountRepository.save(account2);
    }

    @Operation(summary = "Removes incoming friend requests")
    @DeleteMapping("/incomingRequests/{id}/{id2}")
    public void removeIncomingFriendRequestById(@PathVariable Long id, @PathVariable Long id2){
        Account account1 = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account 1 not found"));
        Account account2 = accountRepository.findById(id2)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account1.getIncomingRequests().remove(account2);
        account2.getOutgoingRequests().remove(account1);
        accountRepository.save(account1);
        accountRepository.save(account2);
    }

    @Operation(summary = "Removes all incoming requests from an account")
    @DeleteMapping("/incomingRequests/{id}")
    public void removeAllIncomingFriendRequest(@PathVariable Long id){
        Account account1 = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account 1 not found"));
        while (!account1.getIncomingRequests().isEmpty()) {
            Account account2 = account1.getIncomingRequests().get(0);
            account1.getIncomingRequests().remove(account2);
            account2.getOutgoingRequests().remove(account1);
            accountRepository.save(account1);
            accountRepository.save(account2);
        }
    }

    @Operation(summary = "Removes all outgoing friend requests")
    @DeleteMapping("/outgoingRequests/{id}")
    public void removeAllOutgoingFriendRequest(@PathVariable Long id){
        Account account1 = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account 1 not found"));
        while (!account1.getOutgoingRequests().isEmpty()) {
            Account account2 = account1.getOutgoingRequests().get(0);
            account1.getOutgoingRequests().remove(account2);
            account2.getIncomingRequests().remove(account1);
            accountRepository.save(account1);
            accountRepository.save(account2);
        }
    }

    }


