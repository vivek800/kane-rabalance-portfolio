package kane.rebalance.assig.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class BigDecimalUtil {

    private BigDecimalUtil() {
     }

     
    public static boolean isWithinThreshold(BigDecimal current, BigDecimal target, BigDecimal thresholdPercent) {
        if (current == null || target == null || thresholdPercent == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }
        BigDecimal drift = current.subtract(target).abs();
        BigDecimal threshold = target.multiply(thresholdPercent);
        return drift.compareTo(threshold) < 0;
    }

     
    public static boolean shouldSell(BigDecimal value, BigDecimal minTradeAmount) {
        return value != null && minTradeAmount != null &&
               value.compareTo(BigDecimal.ZERO) > 0 &&
               value.compareTo(minTradeAmount) >= 0;
    }

    
    public static boolean shouldBuy(BigDecimal value, BigDecimal minTradeAmount) {
        return value != null && minTradeAmount != null &&
               value.compareTo(BigDecimal.ZERO) < 0 &&
               value.abs().compareTo(minTradeAmount) >= 0;
    }

    
    public static BigDecimal unrealizedPnL(BigDecimal marketPrice, BigDecimal buyPrice, BigDecimal quantity) {
        if (marketPrice == null || buyPrice == null || quantity == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }
        return marketPrice.subtract(buyPrice).multiply(quantity);
    }

     
    public static BigDecimal safeDivide(BigDecimal dividend, BigDecimal divisor, int scale) {
        if (divisor == null || divisor.compareTo(BigDecimal.ZERO) == 0) {
            throw new ArithmeticException("Division by zero");
        }
        return dividend.divide(divisor, scale, RoundingMode.HALF_UP);
    }
}
