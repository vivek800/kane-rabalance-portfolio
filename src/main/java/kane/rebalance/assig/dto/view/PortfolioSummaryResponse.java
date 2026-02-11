package kane.rebalance.assig.dto.view;

import java.time.LocalDateTime;

public record PortfolioSummaryResponse(
        String name,
        String correlationId,
        LocalDateTime createdDate
) {}
