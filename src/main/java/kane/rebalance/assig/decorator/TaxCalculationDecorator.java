package kane.rebalance.assig.decorator;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import kane.rebalance.assig.entity.TradeOrder;

@Component
public class TaxCalculationDecorator implements TradeOrderProcessor {

    private final TradeOrderProcessor wrappedProcessor;

    public TaxCalculationDecorator(@Qualifier("baseTradeProcessor") TradeOrderProcessor processor) {
        this.wrappedProcessor = processor;
    }

    @Override
    public void process(TradeOrder order) {
        // First, delegate to wrapped processor (saves order)
        wrappedProcessor.process(order);

        // Then calculate tax
        BigDecimal pnl = order.getRealizedPnL();
        
        if (pnl != null) {
            BigDecimal tax = pnl.multiply(BigDecimal.valueOf(0.15)); // Example 15% tax
            System.out.println("Calculated tax: " + tax + " for order: " + order);
        }
    }
}
