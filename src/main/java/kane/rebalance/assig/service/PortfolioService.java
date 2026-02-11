package kane.rebalance.assig.service;

import kane.rebalance.assig.dto.TradeRequestDTO;
import kane.rebalance.assig.dto.preview.PortfolioTradePreviewResponse;
import kane.rebalance.assig.dto.view.PortfolioSummaryResponse;
import kane.rebalance.assig.dto.view.PortfolioViewResponse;
import kane.rebalance.assig.entity.Portfolio;
import kane.rebalance.assig.entity.TaxLot;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface PortfolioService {

    Portfolio createPortfolio(String name);

    void addAssetToPortfolioByCorrelation(
            String portfolioCorrelationId,
            String assetCorrelationId,
            BigDecimal targetAllocation
    );

    void updateTargetAllocationByCorrelation(
            String portfolioCorrelationId,
            String assetCorrelationId,
            BigDecimal newTarget
    );

    void executeTradeByCorrelation(
            String portfolioCorrelationId,
            String assetCorrelationId,
            TradeRequestDTO request
    );

    PortfolioTradePreviewResponse previewTradesByCorrelationId(String correlationId);

    PortfolioViewResponse getPortfolioViewByCorrelationId(String correlationId);

    List<PortfolioSummaryResponse> getAllPortfolios(int page, int size);
}
