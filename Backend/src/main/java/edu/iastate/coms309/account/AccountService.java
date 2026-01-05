package edu.iastate.coms309.account;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Optional<Account> getAccountById(Long id) {
        return accountRepository.findById(id);
    }

    public Optional<Account> getAccountByUsername(String username) {
        return accountRepository.findByUsername(username);
    }

    public Boolean passwordCheck(Account account, String password) {
        return password.equals(account.getPassword());

    }

    public Account createAccount(Account account) {
        if (accountRepository.existsByUsername(account.getUsername())) {
            throw new IllegalArgumentException("Username already exists!");
        }

        // Check for existing email
        if (accountRepository.existsByEmail(account.getEmail())) {
            throw new IllegalArgumentException("Email already exists!");
        }
        if (account.getPassword() == null) {
            throw new RuntimeException("No password provided");
        }
        if (account.getUsername() == null) {
            throw new RuntimeException("No username provided");
        }
        if (account.getEmail() == null) {
            throw new RuntimeException("No email provided");
        }
        return accountRepository.save(account);
    }

    public Account updateAccount(Long id, Account accountDetails) {
        Account account = accountRepository.findById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        account.setUsername(accountDetails.getUsername());
        account.setEmail(accountDetails.getEmail());
        account.setPassword(accountDetails.getPassword());
        return accountRepository.save(account);
    }

    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id).orElseThrow(() -> new RuntimeException("Account not found"));
        while (!account.getFriends().isEmpty()) {
            Account account2 = account.getFriends().get(0);
            account.getFriends().remove(account2);
            account2.getFriends().remove(account);
            accountRepository.save(account);
            accountRepository.save(account2);
        }
        while (!account.getOutgoingRequests().isEmpty()) {
            Account account2 = account.getOutgoingRequests().get(0);
            account.getOutgoingRequests().remove(account2);
            account2.getIncomingRequests().remove(account);
            accountRepository.save(account);
            accountRepository.save(account2);
        }
        while (!account.getIncomingRequests().isEmpty()) {
            Account account2 = account.getIncomingRequests().get(0);
            account.getIncomingRequests().remove(account2);
            account2.getOutgoingRequests().remove(account);
            accountRepository.save(account);
            accountRepository.save(account2);
        }
        accountRepository.deleteById(id);
    }
}