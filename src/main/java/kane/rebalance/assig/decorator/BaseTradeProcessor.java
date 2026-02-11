package kane.rebalance.assig.decorator;

import org.springframework.stereotype.Component;
import kane.rebalance.assig.entity.TradeOrder;
import kane.rebalance.assig.repository.TradeOrderRepository;

@Component
public class BaseTradeProcessor implements TradeOrderProcessor {

    private final TradeOrderRepository repository;

    public BaseTradeProcessor(TradeOrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public void process(TradeOrder order) {
        
        repository.save(order);
        System.out.println("TradeOrder persisted: " + order);
    }
}
