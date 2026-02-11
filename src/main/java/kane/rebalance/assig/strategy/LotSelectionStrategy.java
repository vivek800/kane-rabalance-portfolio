package kane.rebalance.assig.strategy;

 
 
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import kane.rebalance.assig.entity.TaxLot;

public interface LotSelectionStrategy {

    List<TaxLot> selectLotsForSell(
            List<TaxLot> availableLots,
            BigDecimal requiredQuantity,
            BigDecimal marketPrice,
            LocalDate tradeDate
    );
}


