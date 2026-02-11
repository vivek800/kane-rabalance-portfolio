package kane.rebalance.assig.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import kane.rebalance.assig.entity.TradeOrder;

@Repository
public interface TradeOrderRepository extends JpaRepository<TradeOrder, Long> {

     
    List<TradeOrder> findByPortfolioId(Long portfolioId);

     
    List<TradeOrder> findByTradeType(String tradeType);
}
