package edu.iastate.coms309.account;

import edu.iastate.coms309.usercard.UserCard;
import edu.iastate.coms309.usercard.UserCardRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @Autowired
    private UserCardRepository userCardRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Operation(summary = "Returns all accounts")
    @GetMapping
    public List<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @Operation(summary = "Returns account based on Id")
    @GetMapping("/{id}")
    public Account getAccountById(@PathVariable Long id) {
        return accountService.getAccountById(id).orElseThrow(() -> new RuntimeException("Account not found"));
    }

    @Operation(summary = "Returns account by username")
    @GetMapping("/username/{username}")
    public Account getAccountByUsername(@PathVariable String username) {
        return accountService.getAccountByUsername(username).orElseThrow(() -> new RuntimeException("Account not found"));
    }

    @Operation(summary = "Returns account privileges")
    @GetMapping("/{id}/status")
    public String getAccountStatusString(@PathVariable Long id) {
        Account account= accountService.getAccountById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        return ("VIP: " + account.getVIP() + "\n" + "Admin: " + account.getAdmin());
    }

    @Operation(summary = "Returns boolean of VIP status")
    @GetMapping("/{id}/VIP")
    public boolean getVipStatus(@PathVariable Long id) {
        Account account = accountService.getAccountById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        return account.getVIP();
    }

    @Operation(summary = "Returns boolean of Admin status")
    @GetMapping("/{id}/Admin")
    public boolean getAdminStatus(@PathVariable Long id) {
        Account account = accountService.getAccountById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        return account.getAdmin();
    }

    @Operation(summary = "Logs in to app")
    @GetMapping("/{id}/{password}")
    public Boolean getLogin(@PathVariable Long id, @PathVariable String password) {
        Account account= accountService.getAccountById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        return accountService.passwordCheck(account, password);
    }

    @Operation(summary = "Returns cards that an account has")
    @GetMapping("/{id}/cards")
    public List<UserCard> getCardsByAccount(@PathVariable Long id) {
        return userCardRepository.findByAccountId(id);
    }

    @Operation(summary = "Creates an account")
    @PostMapping
    public Account createAccount(@RequestBody Account account) {
        return accountService.createAccount(account);
    }

    @Operation(summary = "Updates an account based on Id")
    @PutMapping("/{id}")
    public Account updateAccount(@PathVariable Long id, @RequestBody Account accountDetails) {
        return accountService.updateAccount(id, accountDetails);
    }

    @Operation(summary = "Changes VIP status to true")
    @PutMapping("/{id}/VIP/true")
    public Account setVIPTrue(@PathVariable Long id) {
        Account account = accountService.getAccountById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        account.setVIP(true);
        return accountRepository.save(account);
    }

    @Operation(summary = "Changes VIP status to false")
    @PutMapping("/{id}/VIP/false")
    public Account setVIPFalse(@PathVariable Long id) {
        Account account = accountService.getAccountById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        account.setVIP(false);
        return accountRepository.save(account);
    }

    @Operation(summary = "Changes Admin status to true")
    @PutMapping("/{id}/Admin/true")
    public Account setAdminTrue(@PathVariable Long id) {
        Account account = accountService.getAccountById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        account.setAdmin(true);
        return accountRepository.save(account);
    }

    @Operation(summary = "Changes Admin status to false")
    @PutMapping("/{id}/Admin/false")
    public Account setAdminFalse(@PathVariable Long id) {
        Account account = accountService.getAccountById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        account.setAdmin(false);
        return accountRepository.save(account);
    }

    @Operation(summary = "Deletes an account based on Id")
    @DeleteMapping("/{id}")
    public void deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
    }
}