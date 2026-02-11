package kane.rebalance.assig.dto;

public record AssetResponseDTO(
        String symbol,
        String assetClass,
        String correlationId
) {}
