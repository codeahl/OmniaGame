package edu.iastate.coms309.trading;

import edu.iastate.coms309.account.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TradeRepository extends JpaRepository<Trade, Long> {
    List<Trade> findByUser1OrUser2(Account user1, Account user2);
    List<Trade> findByUser1AndStatus(Account user1, Trade.TradeStatus status);
    List<Trade> findByUser2AndStatus(Account user2, Trade.TradeStatus status);
    List<Trade> findByStatus(Trade.TradeStatus status);

}