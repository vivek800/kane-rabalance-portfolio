package kane.rebalance.assig.strategy;

import kane.rebalance.assig.config.RebalanceConfig;
import kane.rebalance.assig.entity.TaxLot;
import kane.rebalance.assig.repository.TaxLotRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TaxAwareLotSelectionStrategy implements LotSelectionStrategy {

    private final RebalanceConfig config;
    private final TaxLotRepository taxLotRepository;

    public TaxAwareLotSelectionStrategy(RebalanceConfig config,
                                        TaxLotRepository taxLotRepository) {
        this.config = config;
        this.taxLotRepository = taxLotRepository;
    }

    @Override
    public List<TaxLot> selectLotsForSell(
            List<TaxLot> availableLots,
            BigDecimal requiredQuantity,
            BigDecimal marketPrice,
            LocalDate tradeDate
    ) {
        if (requiredQuantity.signum() <= 0) {
            return List.of();
        }

        
        List<TaxLot> candidates = availableLots.stream()
                .filter(lot -> !isWashSaleViolation(lot, tradeDate, marketPrice))
                .sorted(lotPriorityComparator(marketPrice, tradeDate))
                .toList();

        return pickRequiredQuantity(candidates, requiredQuantity);
    }


 
    private List<TaxLot> pickRequiredQuantity(
            List<TaxLot> sortedLots,
            BigDecimal requiredQuantity
    ) {
        List<TaxLot> selected = new ArrayList<>();
        BigDecimal accumulated = BigDecimal.ZERO;

        for (TaxLot lot : sortedLots) {
            if (accumulated.compareTo(requiredQuantity) >= 0) break;

            BigDecimal remaining = requiredQuantity.subtract(accumulated);
            BigDecimal qtyToUse = lot.getQuantity().min(remaining);

            if (qtyToUse.signum() > 0) {

                 lot.setQuantity(lot.getQuantity().subtract(qtyToUse));

               
                TaxLot sellPortion = new TaxLot(
                        lot.getPortfolioId(),
                        lot.getAssetId(),
                        qtyToUse,
                        lot.getBuyPrice(),
                        lot.getBuyDate(),
                        lot.isShortTerm()
                );

                selected.add(sellPortion);
                accumulated = accumulated.add(qtyToUse);
            }
        }

        return selected;
    }


 
    private Comparator<TaxLot> lotPriorityComparator(BigDecimal marketPrice, LocalDate tradeDate) {
        return Comparator
                .comparingInt((TaxLot lot) -> calculatePriority(lot, marketPrice, tradeDate))
                .thenComparing(
                        Comparator.comparing((TaxLot lot) -> unrealizedPnL(lot, marketPrice), Comparator.reverseOrder())
                )
                .thenComparing(TaxLot::getBuyDate);
    }


    private int calculatePriority(TaxLot lot, BigDecimal marketPrice, LocalDate tradeDate) {
        boolean isLongTerm = java.time.temporal.ChronoUnit.DAYS.between(lot.getBuyDate(), tradeDate) >= 365;
        BigDecimal pnl = unrealizedPnL(lot, marketPrice);

        if (pnl.signum() < 0 && !isLongTerm) return 1;  // Short-Term Loss
        if (pnl.signum() < 0) return 2;                 // Long-Term Loss
        if (isLongTerm) return 3;                        // Long-Term Gain
        return 4;                                       // Short-Term Gain
    }




    // ---------- Wash-Sale Rule ----------

    private boolean isWashSaleViolation(
            TaxLot lot,
            LocalDate tradeDate,
            BigDecimal marketPrice
    ) {
        BigDecimal pnl = unrealizedPnL(lot, marketPrice);

         if (pnl.signum() >= 0)
            return false;

        LocalDate from = tradeDate.minusDays(config.washSaleDays());
        LocalDate to   = tradeDate.plusDays(config.washSaleDays());

        return taxLotRepository.existsPurchaseWithinWindow(
                lot.getAssetId(), from, to
        );
    }


    

    private BigDecimal unrealizedPnL(TaxLot lot, BigDecimal marketPrice) {
        return marketPrice
                .subtract(lot.getBuyPrice())
                .multiply(lot.getQuantity());
    }
}
