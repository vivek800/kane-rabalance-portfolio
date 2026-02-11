package kane.rebalance.assig.factory;

import java.math.BigDecimal;

import kane.rebalance.assig.entity.TradeOrder;
import kane.rebalance.assig.entity.TradeType;

public class TradeOrderFactory {

    private TradeOrderFactory() {
         
    }

    public static TradeOrder createSellOrder(
            Long portfolioId,
            Long assetId,
            BigDecimal quantity,
            BigDecimal realizedPnL) {

        return new TradeOrder.Builder()
                .portfolioId(portfolioId)
                .assetId(assetId)
                .tradeType(TradeType.SELL)
                .quantity(quantity)
                .realizedPnL(realizedPnL)
                .build();
    }

    public static TradeOrder createBuyOrder(
            Long portfolioId,
            Long assetId,
            BigDecimal quantity) {

        return new TradeOrder.Builder()
                .portfolioId(portfolioId)
                .assetId(assetId)
                .tradeType(TradeType.BUY)
                .quantity(quantity)
                .realizedPnL(BigDecimal.ZERO)
                .build();
    }
}
