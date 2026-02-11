package kane.rebalance.assig.builder;

import kane.rebalance.assig.entity.TradeOrder;
import kane.rebalance.assig.entity.TradeType;

import java.math.BigDecimal;

public class TradeOrderBuilder {

    private Long portfolioId;
    private Long assetId;
    private BigDecimal quantity;
    private BigDecimal realizedPnL = BigDecimal.ZERO;
    private TradeType tradeType;

    public static TradeOrderBuilder sell() {
        TradeOrderBuilder builder = new TradeOrderBuilder();
        builder.tradeType = TradeType.SELL;
        return builder;
    }

    public static TradeOrderBuilder buy() {
        TradeOrderBuilder builder = new TradeOrderBuilder();
        builder.tradeType = TradeType.BUY;
        return builder;
    }

    public TradeOrderBuilder forPortfolio(Long portfolioId) {
        this.portfolioId = portfolioId;
        return this;
    }

    public TradeOrderBuilder forAsset(Long assetId) {
        this.assetId = assetId;
        return this;
    }

    public TradeOrderBuilder withQuantity(BigDecimal qty) {
        this.quantity = qty;
        return this;
    }

    public TradeOrderBuilder withPnL(BigDecimal pnl) {
        this.realizedPnL = pnl;
        return this;
    }

    public TradeOrder build() {
        return new TradeOrder.Builder()
                .portfolioId(portfolioId)
                .assetId(assetId)
                .tradeType(tradeType)
                .quantity(quantity)
                .realizedPnL(realizedPnL)
                .build();
    }
}
