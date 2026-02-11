package kane.rebalance.assig.service;

import java.math.BigDecimal;

public interface PriceService  {

	 BigDecimal getCurrentPrice(Long assetId);
}
