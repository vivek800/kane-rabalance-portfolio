package kane.rebalance.assig.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import kane.rebalance.assig.entity.TradeType;

public record TradeCommand(
        String portfolioRef,     
        String assetRef,
        TradeType tradeType,       
        BigDecimal quantity,
        LocalDate tradeDate
) {}