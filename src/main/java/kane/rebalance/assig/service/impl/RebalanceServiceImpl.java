package kane.rebalance.assig.service.impl;

import kane.rebalance.assig.config.RebalanceConfig;
import kane.rebalance.assig.dto.ErrorCode;
import kane.rebalance.assig.dto.RebalancePreview.PlannedTrade;
import kane.rebalance.assig.dto.RebalancePreview.RebalancePreviewResponse;
import kane.rebalance.assig.dto.RebalanceStatus;
import kane.rebalance.assig.entity.RebalanceRequest;
import kane.rebalance.assig.entity.TradeOrder;
import kane.rebalance.assig.exception.BusinessException;
import kane.rebalance.assig.repository.PortfolioRepository;
import kane.rebalance.assig.repository.RebalanceRequestRepository;
import kane.rebalance.assig.repository.TradeOrderRepository;
import kane.rebalance.assig.service.LiquidationService;
import kane.rebalance.assig.service.MarketPriceService;
import kane.rebalance.assig.service.RebalanceService;
import kane.rebalance.assig.util.RebalanceEvaluator;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RebalanceServiceImpl implements RebalanceService {

    private final PortfolioRepository portfolioRepository;
    private final MarketPriceService marketPriceService;
    private final LiquidationService liquidationService;
    private final TradeOrderRepository tradeOrderRepository;
    private final RebalanceRequestRepository rebalanceRequestRepository;
    private final RebalanceEvaluator evaluator;

    public RebalanceServiceImpl(
            PortfolioRepository portfolioRepository,
            MarketPriceService marketPriceService,
            LiquidationService liquidationService,
            TradeOrderRepository tradeOrderRepository,
            RebalanceRequestRepository rebalanceRequestRepository
    ) {
        this.portfolioRepository = portfolioRepository;
        this.marketPriceService = marketPriceService;
        this.liquidationService = liquidationService;
        this.tradeOrderRepository = tradeOrderRepository;
        this.rebalanceRequestRepository = rebalanceRequestRepository;

        RebalanceConfig config = RebalanceConfig.getInstance();
        this.evaluator = new RebalanceEvaluator(
                config.driftThreshold(),
                config.minTradeAmount()
        );
    }

 
    @Override
    @Transactional
    public String executeRebalance(String portfolioRefId) {

        var portfolio = portfolioRepository.findByCorrelationId(portfolioRefId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.PORTFOLIO_NOT_FOUND,
                        "Portfolio not found"
                ));

        String rebalanceRefId = UUID.randomUUID().toString();

        RebalanceRequest request = new RebalanceRequest();
        
        request.setPortfolioId(portfolio.getId());
        request.setCorrelationId(rebalanceRefId);
        request.setStatus(RebalanceStatus.INITIATED.name());
        rebalanceRequestRepository.save(request);

        portfolioRepository.getAssetIds(portfolio.getId())
                .forEach(assetId ->
                        rebalanceAsset(portfolio.getId(), assetId)
                );

        return rebalanceRefId;
    }


    @Override
    @Transactional(readOnly = true)
    public RebalancePreviewResponse previewRebalance(String portfolioRefId) {

        var portfolio = portfolioRepository.findByCorrelationId(portfolioRefId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.PORTFOLIO_NOT_FOUND,
                        "Portfolio not found"
                ));

        Long portfolioId = portfolio.getId();
        BigDecimal totalValue =
                portfolioRepository.calculateTotalMarketValue(portfolioId);

        List<PlannedTrade> trades = new ArrayList<>();

        if (totalValue.signum() == 0) {
            return new RebalancePreviewResponse(
                    portfolioId,
                    portfolio.getName(),
                    trades,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
            );
        }

        for (Long assetId : portfolioRepository.getAssetIds(portfolioId)) {

            BigDecimal assetValue =
                    portfolioRepository.calculateAssetMarketValue(portfolioId, assetId);

            BigDecimal target =
                    portfolioRepository.getTargetAllocation(portfolioId, assetId);

            if (assetValue == null || target == null) continue;

            BigDecimal current =
                    assetValue.divide(totalValue, 4, RoundingMode.HALF_UP);

            BigDecimal drift = current.subtract(target);

            if (evaluator.isDriftWithinThreshold(current, target)) {
                trades.add(PlannedTrade.hold(assetId));
                continue;
            }

            BigDecimal price = marketPriceService.getLatestPrice(assetId);

            BigDecimal tradeValue = drift.abs().multiply(totalValue);
            BigDecimal qty = tradeValue.divide(price, 4, RoundingMode.HALF_UP);

            trades.add(
                    drift.signum() > 0
                            ? PlannedTrade.sell(assetId, qty)
                            : PlannedTrade.buy(assetId, qty)
            );
        }

        return new RebalancePreviewResponse(
                portfolioId,
                portfolio.getName(),
                trades,
                totalValue,
                totalValue
        );
    }

     
    private void rebalanceAsset(Long portfolioId, Long assetId) {

        BigDecimal assetValue =
                portfolioRepository.calculateAssetMarketValue(portfolioId, assetId);

        BigDecimal totalValue =
                portfolioRepository.calculateTotalMarketValue(portfolioId);

        if (assetValue == null || totalValue.signum() == 0) return;

        BigDecimal current =
                assetValue.divide(totalValue, 4, RoundingMode.HALF_UP);

        BigDecimal target =
                portfolioRepository.getTargetAllocation(portfolioId, assetId);

        if (evaluator.isDriftWithinThreshold(current, target)) return;

        BigDecimal price = marketPriceService.getLatestPrice(assetId);
        BigDecimal drift = current.subtract(target);

        if (drift.signum() > 0) {
            liquidationService.sell(portfolioId, assetId, price, drift.abs());
        } else {
            liquidationService.buy(portfolioId, assetId, drift.abs());
        }
    }

 
    @Override
    public List<TradeOrder> getTradeOrders(String portfolioRefId) {

        Long portfolioId = portfolioRepository.findByCorrelationId(portfolioRefId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.PORTFOLIO_NOT_FOUND,
                        "Portfolio not found"
                ))
                .getId();

        return tradeOrderRepository.findByPortfolioId(portfolioId);
    }
}
