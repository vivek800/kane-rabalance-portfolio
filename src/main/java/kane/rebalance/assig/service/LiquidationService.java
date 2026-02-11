package kane.rebalance.assig.service;

import java.math.BigDecimal;

public interface LiquidationService {

    void sell(Long portfolioId, Long assetId,
              BigDecimal price, BigDecimal qtyToSell);

    void buy(Long portfolioId, Long assetId, BigDecimal qty);
}
