package kane.rebalance.assig.service;

import java.math.BigDecimal;

public interface MarketPriceService {

    BigDecimal getLatestPriceByRefId(String assetRefId);

    void updatePriceByRefId(String assetRefId, BigDecimal price);

	BigDecimal getLatestPrice(Long assetId);
}
