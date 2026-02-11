package kane.rebalance.assig.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import kane.rebalance.assig.decorator.BaseTradeProcessor;
import kane.rebalance.assig.decorator.TaxCalculationDecorator;
import kane.rebalance.assig.decorator.TradeOrderProcessor;

@Configuration
public class TradeOrderConfig {

     @Bean
     @Primary
    public TradeOrderProcessor tradeOrderProcessor(BaseTradeProcessor baseProcessor) {
         return new TaxCalculationDecorator(baseProcessor);
    }
}
