package kane.rebalance.assig.dto;

import java.math.BigDecimal;

public record AddAssetToPortfolioRequest(
        String portfolioRefId,
        String assetRefId,
        BigDecimal targetAllocation
) {}
