package kane.rebalance.assig.dto.view;

import java.math.BigDecimal;

public record AssetView(
        String assetName,
        BigDecimal targetAllocation,
        BigDecimal currentAllocation
) {}
