package kane.rebalance.assig.dto.preview;

import java.math.BigDecimal;

import kane.rebalance.assig.dto.TradeAction;

public record AssetTradePreview(
		
        Long assetId,
        String assetSymbol,
        TradeAction action,
         
        BigDecimal quantity,
        boolean executable,
        String reason
) {}
