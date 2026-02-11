package kane.rebalance.assig.decorator;

 
import kane.rebalance.assig.entity.TradeOrder;

import java.math.BigDecimal;

 public interface TradeOrderProcessor {
    void process(TradeOrder order);
}

 

 