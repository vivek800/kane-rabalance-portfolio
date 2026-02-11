package kane.rebalance.assig.util;

 
import java.math.BigDecimal;

public class RebalanceEvaluator {

    private final BigDecimal driftThreshold;
    private final BigDecimal minTradeAmount;

    public RebalanceEvaluator(BigDecimal driftThreshold, BigDecimal minTradeAmount) {
        this.driftThreshold = driftThreshold;
        this.minTradeAmount = minTradeAmount;
    }

    public boolean isDriftWithinThreshold(BigDecimal current, BigDecimal target) {
        BigDecimal driftPercent = current.subtract(target).abs();
        BigDecimal threshold = target.multiply(driftThreshold);
        return driftPercent.compareTo(threshold) < 0;
    }

    public boolean shouldSell(BigDecimal drift) {
        return drift.compareTo(BigDecimal.ZERO) > 0
                && drift.compareTo(minTradeAmount) >= 0;
    }

    public boolean shouldBuy(BigDecimal drift) {
        return drift.compareTo(BigDecimal.ZERO) < 0
                && drift.abs().compareTo(minTradeAmount) >= 0;
    }
}

