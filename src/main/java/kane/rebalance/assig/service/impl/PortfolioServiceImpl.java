package kane.rebalance.assig.service.impl;

import kane.rebalance.assig.config.RebalanceConfig;
import kane.rebalance.assig.entity.*;
import kane.rebalance.assig.exception.BusinessException;
import kane.rebalance.assig.repository.*;
import kane.rebalance.assig.service.PortfolioService;
import kane.rebalance.assig.strategy.LotSelectionStrategy;
import kane.rebalance.assig.support.CorrelationIdSupplier;
import kane.rebalance.assig.service.PriceService;
import kane.rebalance.assig.decorator.TradeOrderProcessor;
import kane.rebalance.assig.dto.ErrorCode;
import kane.rebalance.assig.dto.TradeAction;
import kane.rebalance.assig.dto.TradeRequestDTO;
import kane.rebalance.assig.dto.preview.AssetTradePreview;
import kane.rebalance.assig.dto.preview.PortfolioTradePreviewResponse;
import kane.rebalance.assig.dto.view.AssetView;
import kane.rebalance.assig.dto.view.PortfolioSummaryResponse;
import kane.rebalance.assig.dto.view.PortfolioViewResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PortfolioServiceImpl implements PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final PortfolioAssetRepository portfolioAssetRepository;
    private final AssetRepository assetRepository;
    private final TaxLotRepository taxLotRepository;
    private final LotSelectionStrategy lotStrategy;
    private final PriceService priceService;
    private final TradeOrderProcessor tradeOrderProcessor;
    private final RealizedGainRepository realizedGainRepository;
    private final CorrelationIdSupplier correlationIdSupplier;

    public PortfolioServiceImpl(PortfolioRepository portfolioRepository,
                                PortfolioAssetRepository portfolioAssetRepository,
                                AssetRepository assetRepository,
                                TaxLotRepository taxLotRepository,
                                LotSelectionStrategy lotStrategy,
                                PriceService priceService,
                                TradeOrderProcessor tradeOrderProcessor,
                                RealizedGainRepository realizedGainRepository,
                                CorrelationIdSupplier correlationIdSupplier) {
        this.portfolioRepository = portfolioRepository;
        this.portfolioAssetRepository = portfolioAssetRepository;
        this.assetRepository = assetRepository;
        this.taxLotRepository = taxLotRepository;
        this.lotStrategy = lotStrategy;
        this.priceService = priceService;
        this.tradeOrderProcessor = tradeOrderProcessor;
        this.realizedGainRepository = realizedGainRepository;
        this.correlationIdSupplier = correlationIdSupplier;
    }

    private String correlationId() {
        return correlationIdSupplier.get();
    }

    @Override
    @Transactional
    public Portfolio createPortfolio(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Portfolio name cannot be empty");
        }

        if (portfolioRepository.findByName(name).isPresent()) {
            throw new BusinessException(
                    ErrorCode.PORTFOLIO_ALREADY_EXISTS,
                    "Portfolio with name '" + name + "' already exists"
            );
        }

        Portfolio portfolio = new Portfolio();
        portfolio.setName(name);
        portfolio.setCorrelationId(java.util.UUID.randomUUID().toString());
        portfolio.setCreatedDate(LocalDateTime.now());

        return portfolioRepository.save(portfolio);
    }


    
    @Transactional
    public void addAssetToPortfolio(Long portfolioId, Long assetId, BigDecimal targetAllocation) {
        if (targetAllocation == null || targetAllocation.signum() <= 0 || targetAllocation.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Target allocation must be > 0 and <= 1");
        }

        Portfolio portfolio = findPortfolio(portfolioId);
        Asset asset = findAsset(assetId);

        boolean exists = portfolioAssetRepository.findByPortfolioIdAndAssetId(portfolioId, assetId).isPresent();
        if (exists) {
            throw new RuntimeException("Asset already exists in portfolio");
        }

        PortfolioAsset pa = new PortfolioAsset(portfolio, asset, BigDecimal.ZERO, targetAllocation);
        portfolioAssetRepository.save(pa);
    }

    @Transactional
    public void updateTargetAllocation(Long portfolioId, Long assetId, BigDecimal newTarget) {
        if (newTarget == null || newTarget.signum() <= 0 || newTarget.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Target allocation must be > 0 and <= 1");
        }

        List<PortfolioAsset> assets =
                portfolioAssetRepository.findAllByPortfolio_IdAndAsset_Id(portfolioId, assetId);

        if (assets.isEmpty()) throw new RuntimeException("Asset not found in portfolio");
        if (assets.size() > 1) throw new RuntimeException("Duplicate PortfolioAsset mapping detected");

        PortfolioAsset pa = assets.get(0);
        pa.setTargetAllocation(newTarget);
        portfolioAssetRepository.save(pa);
    }

    
    @Transactional
    public TaxLot buyAsset(Long portfolioId,
                           Long assetId,
                           BigDecimal quantity,
                           BigDecimal buyPrice,
                           LocalDate buyDate) {
        validateBuy(quantity, buyPrice, buyDate);

        boolean shortTerm = isShortTerm(buyDate);

        TaxLot lot = new TaxLot(portfolioId, assetId, quantity, buyPrice, buyDate, shortTerm);
        taxLotRepository.save(lot);

        PortfolioAsset pa = portfolioAssetRepository
                .findByPortfolioIdAndAssetId(portfolioId, assetId)
                .orElseGet(() -> {
                    PortfolioAsset p = new PortfolioAsset();
                    p.setPortfolio(findPortfolio(portfolioId));
                    p.setAsset(findAsset(assetId));
                    p.setCurrentAllocation(BigDecimal.ZERO);
                    p.setTargetAllocation(BigDecimal.ZERO);
                    return portfolioAssetRepository.save(p);
                });

        updateCurrentAllocation(portfolioId, assetId, pa);
        return lot;
    }
    
     

    @Transactional
    public void sellAsset(Long portfolioId,
                          Long assetId,
                          BigDecimal quantityToSell,
                          LocalDate sellDate) {

        if (quantityToSell == null || quantityToSell.signum() <= 0) {
            throw new IllegalArgumentException("Sell quantity must be greater than zero");
        }
        if (sellDate == null || sellDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Sell date cannot be in the future");
        }

        List<TaxLot> lots = taxLotRepository.findByPortfolioIdAndAssetId(portfolioId, assetId);
        if (lots.isEmpty()) throw new RuntimeException("No holdings found for this asset");

        BigDecimal marketPrice = priceService.getCurrentPrice(assetId);

        BigDecimal totalPortfolioValue = calculateTotalPortfolioValue(portfolioId);
        BigDecimal assetValue = calculateAssetValue(portfolioId, assetId);
        BigDecimal currentAllocation = totalPortfolioValue.signum() > 0
                ? assetValue.divide(totalPortfolioValue, 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal targetAllocation = getTargetAllocation(portfolioId, assetId);

        if (currentAllocation.subtract(targetAllocation).abs()
                .compareTo(RebalanceConfig.getInstance().driftThreshold()) < 0) {
            throw new RuntimeException("Drift too small; sell not required");
        }

        BigDecimal tradeValue = marketPrice.multiply(quantityToSell);
        if (tradeValue.compareTo(RebalanceConfig.getInstance().minTradeAmount()) < 0) {
            throw new RuntimeException("Trade value below minimum threshold");
        }

       
        List<TaxLot> eligibleLots = lots.stream()
                .filter(lot -> lot.getBuyDate().plusDays(RebalanceConfig.getInstance().washSaleDays())
                        .isBefore(sellDate))
                .toList();

        if (eligibleLots.isEmpty()) throw new RuntimeException("No eligible lots to sell due to wash-sale rule");

        List<TaxLot> selectedLots = lotStrategy.selectLotsForSell(eligibleLots, quantityToSell, marketPrice, sellDate);

        BigDecimal availableQty = selectedLots.stream()
                .map(TaxLot::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (availableQty.compareTo(quantityToSell) < 0) {
            throw new RuntimeException("Not enough eligible quantity to sell after wash-sale check");
        }

        processSellLots(portfolioId, assetId, quantityToSell, selectedLots, marketPrice);
    }

     

    private void validateBuy(BigDecimal quantity, BigDecimal buyPrice, LocalDate buyDate) {
        if (quantity == null || quantity.signum() <= 0) {
            throw new IllegalArgumentException("Buy quantity must be greater than zero");
        }
        if (buyPrice == null || buyPrice.signum() <= 0) {
            throw new IllegalArgumentException("Buy price must be greater than zero");
        }
        if (buyDate == null || buyDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Buy date cannot be in the future");
        }
    }

    private void processSellLots(Long portfolioId, Long assetId, BigDecimal quantityToSell, List<TaxLot> selectedLots, BigDecimal marketPrice) {
        TradeOrder order = new TradeOrder.Builder()
                .portfolioId(portfolioId)
                .assetId(assetId)
                .tradeType(TradeType.SELL)
                .quantity(quantityToSell)
                .build();

        tradeOrderProcessor.process(order);

        BigDecimal remainingToSell = quantityToSell;
        BigDecimal realizedPnL = BigDecimal.ZERO;

        for (TaxLot lot : selectedLots) {
            BigDecimal sellQty = lot.getQuantity().min(remainingToSell);

            BigDecimal pnl = marketPrice.subtract(lot.getBuyPrice()).multiply(sellQty);
            realizedPnL = realizedPnL.add(pnl);

            RealizedGain gain = new RealizedGain(
                    lot.getId(),
                    order.getId(),
                    sellQty,
                    lot.getBuyPrice(),
                    marketPrice,
                    pnl,
                    lot.isShortTerm(),
                    LocalDate.now()
            );
            realizedGainRepository.save(gain);

            lot.setQuantity(lot.getQuantity().subtract(sellQty));
            remainingToSell = remainingToSell.subtract(sellQty);

            if (remainingToSell.signum() == 0) break;
        }

        taxLotRepository.saveAll(selectedLots);

        if (remainingToSell.signum() > 0) {
            throw new RuntimeException("Not enough quantity to sell after applying lot logic");
        }

        PortfolioAsset pa = portfolioAssetRepository
                .findByPortfolioIdAndAssetId(portfolioId, assetId)
                .orElseThrow(() -> new RuntimeException("PortfolioAsset not found"));

        updateCurrentAllocation(portfolioId, assetId, pa);

        order.setRealizedPnL(realizedPnL);
        tradeOrderProcessor.process(order);
    }

    private void updateCurrentAllocation(Long portfolioId, Long assetId, PortfolioAsset pa) {
        BigDecimal assetValue = calculateAssetValue(portfolioId, assetId);
        BigDecimal totalPortfolioValue = calculateTotalPortfolioValue(portfolioId);

        pa.setCurrentAllocation(
                totalPortfolioValue.signum() > 0
                        ? assetValue.divide(totalPortfolioValue, 4, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO
        );

        portfolioAssetRepository.save(pa);
    }

    private Portfolio findPortfolio(Long portfolioId) {
        return portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new RuntimeException("Portfolio not found"));
    }

    private Asset findAsset(Long assetId) {
        return assetRepository.findById(assetId)
                .orElseThrow(() -> new RuntimeException("Asset not found"));
    }

    private BigDecimal calculateAssetValue(Long portfolioId, Long assetId) {
        return taxLotRepository.findByPortfolioIdAndAssetId(portfolioId, assetId).stream()
                .map(lot -> lot.getBuyPrice().multiply(lot.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateTotalPortfolioValue(Long portfolioId) {
        return portfolioAssetRepository.findAllByPortfolioId(portfolioId).stream()
                .map(pa -> calculateAssetValue(portfolioId, pa.getAsset().getId()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private boolean isShortTerm(LocalDate buyDate) {
        return buyDate.plusYears(1).isAfter(LocalDate.now());
    }

    private BigDecimal getTargetAllocation(Long portfolioId, Long assetId) {
        PortfolioAsset pa = portfolioAssetRepository
                .findByPortfolioIdAndAssetId(portfolioId, assetId)
                .orElseThrow(() -> new RuntimeException("PortfolioAsset not found"));
        return pa.getTargetAllocation();
    }

    @Override
    @Transactional(readOnly = true)
    public PortfolioViewResponse getPortfolioViewByCorrelationId(String correlationId) {

        if (correlationId == null || correlationId.isBlank()) {
            throw new IllegalArgumentException("CorrelationId is required");
        }

        Portfolio portfolio = portfolioRepository
                .findByCorrelationId(correlationId)
                .orElseThrow(() ->
                        new RuntimeException("Invalid correlation reference"));

        List<AssetView> assets =
                portfolioAssetRepository.findAllByPortfolioId(portfolio.getId())
                        .stream()
                        .map(pa -> new AssetView(
                                pa.getAsset().getSymbol(),
                                pa.getTargetAllocation(),
                                pa.getCurrentAllocation()
                        ))
                        .toList();

        return new PortfolioViewResponse(
                portfolio.getName(),
                assets
        );
    }

     
    @Transactional
    public void executeTrade(
            Long portfolioId,
            Long assetId,
            TradeRequestDTO request
    ) {

        if (request.getTradeType() == null) {
            throw new IllegalArgumentException("Trade type is required");
        }

        if (request.getQuantity() == null || request.getQuantity().signum() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        switch (request.getTradeType()) {

            case BUY -> {
                if (request.getPrice() == null || request.getPrice().signum() <= 0) {
                    throw new IllegalArgumentException("Buy price is required");
                }
                if (request.getTradeDate() == null) {
                    throw new IllegalArgumentException("Buy date is required");
                }

                buyAsset(
                        portfolioId,
                        assetId,
                        request.getQuantity(),
                        request.getPrice(),
                        request.getTradeDate()
                );
            }

            case SELL -> {
                if (request.getTradeDate() == null) {
                    throw new IllegalArgumentException("Sell date is required");
                }

                sellAsset(
                        portfolioId,
                        assetId,
                        request.getQuantity(),
                        request.getTradeDate()
                );
            }

            default -> throw new IllegalArgumentException("Unsupported trade type");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PortfolioTradePreviewResponse previewTradesByCorrelationId(String correlationId) {

        if (correlationId == null || correlationId.isBlank()) {
            throw new IllegalArgumentException("CorrelationId is required");
        }

        Portfolio portfolio = portfolioRepository
                .findByCorrelationId(correlationId)
                .orElseThrow(() ->
                        new RuntimeException("Invalid portfolio reference"));

        Long portfolioId = portfolio.getId();  
        List<AssetTradePreview> previews =
                portfolioAssetRepository.findAllByPortfolioId(portfolioId)
                        .stream()
                        .map(pa -> {

                            BigDecimal current = pa.getCurrentAllocation();
                            BigDecimal target  = pa.getTargetAllocation();
                            BigDecimal drift = current.subtract(target).abs();

                            if (drift.compareTo(RebalanceConfig.getInstance().driftThreshold()) < 0) {
                                return new AssetTradePreview(
                                        pa.getAsset().getId(),
                                        pa.getAsset().getSymbol(),
                                        TradeAction.HOLD,
                                        BigDecimal.ZERO,
                                        false,
                                        "DRIFT_WITHIN_THRESHOLD"
                                );
                            }

                            if (current.compareTo(target) > 0) {

                                List<TaxLot> lots =
                                        taxLotRepository.findByPortfolioIdAndAssetId(
                                                portfolioId, pa.getAsset().getId());

                                List<TaxLot> eligibleLots = lots.stream()
                                        .filter(lot ->
                                                lot.getBuyDate()
                                                        .plusDays(RebalanceConfig.getInstance().washSaleDays())
                                                        .isBefore(LocalDate.now()))
                                        .toList();

                                if (eligibleLots.isEmpty()) {
                                    return new AssetTradePreview(
                                            pa.getAsset().getId(),
                                            pa.getAsset().getSymbol(),
                                            TradeAction.SELL,
                                            BigDecimal.ZERO,
                                            false,
                                            "WASH_SALE_RESTRICTION"
                                    );
                                }

                                BigDecimal qty = eligibleLots.stream()
                                        .map(TaxLot::getQuantity)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                                return new AssetTradePreview(
                                        pa.getAsset().getId(),
                                        pa.getAsset().getSymbol(),
                                        TradeAction.SELL,
                                        qty,
                                        true,
                                        "ELIGIBLE_FOR_SELL"
                                );
                            }

                            return new AssetTradePreview(
                                    pa.getAsset().getId(),
                                    pa.getAsset().getSymbol(),
                                    TradeAction.BUY,
                                    target.subtract(current).abs(),
                                    true,
                                    "ELIGIBLE_FOR_BUY"
                            );
                        })
                        .toList();

        return new PortfolioTradePreviewResponse(
                portfolio.getName(),
                previews
        );
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PortfolioSummaryResponse> getAllPortfolios(int page, int size) {

        Page<Portfolio> pageData =
                portfolioRepository.findAll(PageRequest.of(page, size));

        return pageData.getContent()
                .stream()
                .map(p -> new PortfolioSummaryResponse(
                        p.getName(),
                        p.getCorrelationId(),
                        p.getCreatedDate()
                ))
                .toList();
    }

    @Override
    @Transactional
    public void addAssetToPortfolioByCorrelation(
            String portfolioCorrelationId,
            String assetCorrelationId,
            BigDecimal targetAllocation
    ) {
        Portfolio portfolio = portfolioRepository
                .findByCorrelationId(portfolioCorrelationId)
                .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        Asset asset = assetRepository
                .findByCorrelationId(assetCorrelationId)
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        addAssetToPortfolio(portfolio.getId(), asset.getId(), targetAllocation);
    }

    @Override
    @Transactional
    public void updateTargetAllocationByCorrelation(
            String portfolioCorrelationId,
            String assetCorrelationId,
            BigDecimal newTarget
    ) {
        Portfolio portfolio = portfolioRepository
                .findByCorrelationId(portfolioCorrelationId)
                .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        Asset asset = assetRepository
                .findByCorrelationId(assetCorrelationId)
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        updateTargetAllocation(portfolio.getId(), asset.getId(), newTarget);
    }

    @Override
    @Transactional
    public void executeTradeByCorrelation(
            String portfolioCorrelationId,
            String assetCorrelationId,
            TradeRequestDTO request
    ) {
        Portfolio portfolio = portfolioRepository
                .findByCorrelationId(portfolioCorrelationId)
                .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        Asset asset = assetRepository
                .findByCorrelationId(assetCorrelationId)
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        executeTrade(portfolio.getId(), asset.getId(), request);
    }


}