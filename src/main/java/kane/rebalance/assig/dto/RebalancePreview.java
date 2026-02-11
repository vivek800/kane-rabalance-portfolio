package kane.rebalance.assig.dto;

import java.math.BigDecimal;
import java.util.List;

public class RebalancePreview {

    public record PlannedTrade(
            Long assetId,
            BigDecimal currentAllocation,
            BigDecimal targetAllocation,
            String action,      
            BigDecimal quantity,
            BigDecimal expectedPnL
    ) {
        public static PlannedTrade hold(Long assetId) {
            return new PlannedTrade(
                    assetId,
                    null,
                    null,
                    "HOLD",
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
            );
        }

        public static PlannedTrade buy(Long assetId, BigDecimal qty) {
            return new PlannedTrade(
                    assetId,
                    null,
                    null,
                    "BUY",
                    qty,
                    BigDecimal.ZERO
            );
        }

        public static PlannedTrade sell(Long assetId, BigDecimal qty) {
            return new PlannedTrade(
                    assetId,
                    null,
                    null,
                    "SELL",
                    qty,
                    BigDecimal.ZERO
            );
        }
    }

    public record RebalancePreviewResponse(
            Long portfolioId,
            String portfolioName,
            List<PlannedTrade> trades,
            BigDecimal totalPortfolioValueBefore,
            BigDecimal totalPortfolioValueAfter
    ) {

         
        public RebalancePreviewResponse(String portfolioName, List<PlannedTrade> trades) {
            this(null, portfolioName, trades, null, null);
        }

         
        public RebalancePreviewResponse(
                Long portfolioId,
                List<PlannedTrade> trades,
                BigDecimal totalBefore,
                BigDecimal totalAfter
        ) {
            this(portfolioId, null, trades, totalBefore, totalAfter);
        }
    }
}
