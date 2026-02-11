package kane.rebalance.assig.dto.preview;

import java.util.List;

public record PortfolioTradePreviewResponse(
        String portfolioName,
        List<AssetTradePreview> assets
) {}
