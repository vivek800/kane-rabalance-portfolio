package kane.rebalance.assig.util;

import kane.rebalance.assig.builder.TradeOrderBuilder;
import kane.rebalance.assig.decorator.TradeOrderProcessor;
import kane.rebalance.assig.entity.TaxLot;
import kane.rebalance.assig.entity.TradeOrder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class TradeOrderFactory {

    private final TradeOrderProcessor tradeOrderProcessor;

    public TradeOrderFactory(TradeOrderProcessor tradeOrderProcessor) {
        this.tradeOrderProcessor = tradeOrderProcessor;
    }

    public TradeOrder buildSellOrder(TaxLot lot, Long portfolioId, Long assetId, BigDecimal price) {
        BigDecimal pnl = price.subtract(lot.getBuyPrice()).multiply(lot.getQuantity());

        TradeOrder order = TradeOrderBuilder.sell()
                .forPortfolio(portfolioId)
                .forAsset(assetId)
                .withQuantity(lot.getQuantity())
                .withPnL(pnl)
                .build();

        tradeOrderProcessor.process(order); // Spring-managed decorator chain
        return order;
    }

    public TradeOrder buildBuyOrder(Long portfolioId, Long assetId, BigDecimal qty) {
        TradeOrder order = TradeOrderBuilder.buy()
                .forPortfolio(portfolioId)
                .forAsset(assetId)
                .withQuantity(qty)
                .build();

        tradeOrderProcessor.process(order);
        return order;
    }
}
