package edu.iastate.coms309.account;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    // Add this new method
    @Query("SELECT a FROM Account a LEFT JOIN FETCH a.userFriends WHERE a.id = :id")
    Optional<Account> findByIdWithFriends(@Param("id") Long id);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Optional<Account> findByUsername(String username);
}