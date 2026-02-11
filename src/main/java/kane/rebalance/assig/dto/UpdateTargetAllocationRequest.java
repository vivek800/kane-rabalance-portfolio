package kane.rebalance.assig.dto;

import java.math.BigDecimal;

public record UpdateTargetAllocationRequest(
        String portfolioRef,
        String assetRef,
        BigDecimal targetAllocation
) {}

