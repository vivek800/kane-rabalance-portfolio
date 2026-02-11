package kane.rebalance.assig.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MarketPriceRequest(
        @NotNull String assetRefId,
        @NotNull @Positive BigDecimal price
) {}
