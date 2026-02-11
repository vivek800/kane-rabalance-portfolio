package kane.rebalance.assig.service.impl;

import kane.rebalance.assig.entity.TaxLot;
import kane.rebalance.assig.executor.TradeOrderExecutor;
import kane.rebalance.assig.repository.TaxLotRepository;
import kane.rebalance.assig.service.LiquidationService;
import kane.rebalance.assig.strategy.LotSelectionStrategy;
import kane.rebalance.assig.util.TradeOrderFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class LiquidationServiceImpl implements LiquidationService {

    private final TaxLotRepository taxLotRepository;
    private final LotSelectionStrategy lotSelectionStrategy;
    private final TradeOrderFactory tradeOrderFactory;

    public LiquidationServiceImpl(
            TaxLotRepository taxLotRepository,
            LotSelectionStrategy lotSelectionStrategy,
            TradeOrderFactory tradeOrderFactory
    ) {
        this.taxLotRepository = taxLotRepository;
        this.lotSelectionStrategy = lotSelectionStrategy;
        this.tradeOrderFactory = tradeOrderFactory;
    }

    @Override
    public void sell(Long portfolioId, Long assetId, BigDecimal price, BigDecimal qtyToSell) {
        List<TaxLot> lots = taxLotRepository.findByAssetId(assetId);

        List<TaxLot> selectedLots =
                lotSelectionStrategy.selectLotsForSell(lots, qtyToSell, price, LocalDate.now());

        selectedLots.forEach(lot -> {
            TradeOrderExecutor.submit(
                    tradeOrderFactory.buildSellOrder(lot, portfolioId, assetId, price)
            );
        });
    }

    @Override
    public void buy(Long portfolioId, Long assetId, BigDecimal qty) {
        TradeOrderExecutor.submit(
                tradeOrderFactory.buildBuyOrder(portfolioId, assetId, qty)
        );
    }
}
