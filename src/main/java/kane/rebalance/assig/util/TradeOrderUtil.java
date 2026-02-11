package kane.rebalance.assig.util;

import kane.rebalance.assig.decorator.TradeOrderProcessor;
import kane.rebalance.assig.entity.TaxLot;
import kane.rebalance.assig.entity.TradeOrder;
import kane.rebalance.assig.executor.ExecutorSingleton;
import kane.rebalance.assig.cache.CacheSingleton;
import kane.rebalance.assig.builder.TradeOrderBuilder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ExecutorService;

@Component
public class TradeOrderUtil {

    private final TradeOrderProcessor tradeOrderProcessor;
    private static final ExecutorService executor = ExecutorSingleton.getExecutor();
    private static final CacheSingleton cache = CacheSingleton.getInstance();

    public TradeOrderUtil(TradeOrderProcessor tradeOrderProcessor) {
        this.tradeOrderProcessor = tradeOrderProcessor;
    }

    public void submitSell(TaxLot lot, Long portfolioId, Long assetId, BigDecimal currentPrice) {
        executor.submit(() -> {
            BigDecimal pnl = currentPrice.subtract(lot.getBuyPrice()).multiply(lot.getQuantity());
            TradeOrder order = TradeOrderBuilder.sell()
                    .forPortfolio(portfolioId)
                    .forAsset(assetId)
                    .withQuantity(lot.getQuantity())
                    .withPnL(pnl)
                    .build();

            tradeOrderProcessor.process(order); // Spring-managed, saves + tax
            cache.put(order.getId().toString(), order);
        });
    }

    public void submitBuy(Long portfolioId, Long assetId, BigDecimal qty) {
        executor.submit(() -> {
            TradeOrder order = TradeOrderBuilder.buy()
                    .forPortfolio(portfolioId)
                    .forAsset(assetId)
                    .withQuantity(qty)
                    .build();

            tradeOrderProcessor.process(order);
            cache.put(order.getId().toString(), order);
        });
    }

    public List<TaxLot> eligibleLots(List<TaxLot> lots) {
        return lots.stream()
                .filter(lot -> lot.getBuyDate().isBefore(LocalDate.now().minusDays(30)))
                .toList();
    }
}
