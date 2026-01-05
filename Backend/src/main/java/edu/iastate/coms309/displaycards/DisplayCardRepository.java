package edu.iastate.coms309.displaycards;

import edu.iastate.coms309.usercard.UserCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DisplayCardRepository extends JpaRepository<DisplayCards, Long> {
    List<DisplayCards> findByAccountId(Long accountId);
    List<DisplayCards> findByCardId(Long cardId);
}
