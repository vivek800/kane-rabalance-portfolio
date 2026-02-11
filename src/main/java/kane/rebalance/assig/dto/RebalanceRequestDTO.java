package kane.rebalance.assig.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;

public class RebalanceRequestDTO {

	@NotNull(message = "Portfolio ID cannot be null")
    private Long portfolioId;

    public Long getPortfolioId() {
        return portfolioId;
    }

    public void setPortfolioId(Long portfolioId) {
        this.portfolioId = portfolioId;
    }
}

