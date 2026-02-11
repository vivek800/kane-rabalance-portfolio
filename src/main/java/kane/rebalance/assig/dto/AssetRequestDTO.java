package kane.rebalance.assig.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import kane.rebalance.assig.entity.AssetClass;

public record AssetRequestDTO(

        @NotBlank(message = "Symbol must not be empty")
        String symbol,

        @NotNull(message = "Asset class is required")
        AssetClass assetClass
) {}
