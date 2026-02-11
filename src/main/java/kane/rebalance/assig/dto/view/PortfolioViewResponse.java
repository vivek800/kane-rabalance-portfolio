package kane.rebalance.assig.dto.view;

import java.util.List;

public record PortfolioViewResponse(
        String portfolioName,
        List<AssetView> assetView
) {}
