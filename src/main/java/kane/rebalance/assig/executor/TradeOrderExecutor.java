package kane.rebalance.assig.executor;

 
import kane.rebalance.assig.cache.CacheSingleton;
import kane.rebalance.assig.entity.TradeOrder;
import kane.rebalance.assig.executor.ExecutorSingleton;
import kane.rebalance.assig.repository.TradeOrderRepository;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;

@Component
public class TradeOrderExecutor {

    private static final ExecutorService executor = ExecutorSingleton.getExecutor();
    private static TradeOrderRepository repository;
    private static final CacheSingleton cache = CacheSingleton.getInstance();

    public TradeOrderExecutor(TradeOrderRepository repo) {
        repository = repo;
    }

    public static void submit(TradeOrder order) {
        executor.submit(() -> {
            repository.save(order);
            cache.put(order.getId().toString(), order);
        });
    }
}
