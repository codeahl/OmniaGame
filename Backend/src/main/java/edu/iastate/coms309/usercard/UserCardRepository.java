package edu.iastate.coms309.usercard;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import edu.iastate.coms309.account.Account;


public interface UserCardRepository extends JpaRepository<UserCard, Long> {
    List<UserCard> findByAccountId(Long accountId);
    List<UserCard> findByCardId(Long cardId);

    @Query("SELECT uc FROM UserCard uc WHERE uc.account.id = :accountId AND uc.card.id = :cardId")
    List<UserCard> findByAccountAndCardId(@Param("accountId") Long accountId,
                                          @Param("cardId") Long cardId);

    @Query("SELECT uc FROM UserCard uc WHERE uc.account.id = :accountId AND uc.card.id = :cardId AND uc.shiny = :shiny")
    List<UserCard> findByAccountAndCardIdAndShiny(
            @Param("accountId") Long accountId,
            @Param("cardId") Long cardId,
            @Param("shiny") boolean shiny);

    @Query("SELECT uc FROM UserCard uc WHERE uc.account.id = :accountId AND uc.card.id = :cardId AND uc.premium = :premium")
    List<UserCard> findByAccountAndCardIdAndPremium(
            @Param("accountId") Long accountId,
            @Param("cardId") Long cardId,
            @Param("premium") boolean premium);

    @Query("SELECT uc FROM UserCard uc WHERE uc.account.id = :accountId AND uc.card.id = :cardId AND uc.shiny = :shiny AND uc.premium = :premium")
    List<UserCard> findByAccountAndCardIdAndShinyAndPremium(
            @Param("accountId") Long accountId,
            @Param("cardId") Long cardId,
            @Param("shiny") boolean shiny,
            @Param("premium") boolean premium);
}