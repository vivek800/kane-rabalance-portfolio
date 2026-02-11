package kane.rebalance.assig.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import kane.rebalance.assig.entity.TradeType;

public record TradeCommand(
        String portfolioRefId,
        String assetRefId,
        TradeRequestDTO trade
) {}
