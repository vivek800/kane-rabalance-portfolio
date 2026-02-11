package kane.rebalance.assig.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import kane.rebalance.assig.repository.TaxLotRepository;
import kane.rebalance.assig.strategy.LotSelectionStrategy;
import kane.rebalance.assig.strategy.TaxAwareLotSelectionStrategy;

@Configuration
public class StrategyConfig {

    private final TaxLotRepository taxLotRepository;

    public StrategyConfig(TaxLotRepository taxLotRepository) {
        this.taxLotRepository = taxLotRepository;
    }

    @Bean
    public LotSelectionStrategy lotSelectionStrategy() {
        return new TaxAwareLotSelectionStrategy(RebalanceConfig.getInstance(), taxLotRepository);
    }
}
