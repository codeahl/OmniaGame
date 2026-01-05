package edu.iastate.coms309.xp;

import edu.iastate.coms309.account.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface XpRepository extends JpaRepository<XP, Long> {
    Optional<XP> findByUserId(Long userId);
    Optional<XP> findByUser(Account user);
}