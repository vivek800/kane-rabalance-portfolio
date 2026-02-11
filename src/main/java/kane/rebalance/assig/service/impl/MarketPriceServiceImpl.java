package kane.rebalance.assig.service.impl;

import kane.rebalance.assig.dto.ErrorCode;
import kane.rebalance.assig.entity.Asset;
import kane.rebalance.assig.entity.MarketPrice;
import kane.rebalance.assig.exception.BusinessException;
import kane.rebalance.assig.repository.AssetRepository;
import kane.rebalance.assig.repository.MarketPriceRepository;
import kane.rebalance.assig.service.MarketPriceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class MarketPriceServiceImpl implements MarketPriceService {

    private final MarketPriceRepository marketPriceRepository;
    private final AssetRepository assetRepository;

    public MarketPriceServiceImpl(
            MarketPriceRepository marketPriceRepository,
            AssetRepository assetRepository
    ) {
        this.marketPriceRepository = marketPriceRepository;
        this.assetRepository = assetRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getLatestPriceByRefId(String assetRefId) {

        Long assetId = assetRepository.findByCorrelationId(assetRefId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ASSET_NOT_FOUND,
                        "Asset not found for reference: " + assetRefId
                ))
                .getId();

        return marketPriceRepository
                .findTopByAssetIdOrderByAsOfDateDesc(assetId)
                .map(MarketPrice::getPrice)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ASSET_ALREADY_EXISTS,
                        "No market price available for asset"
                ));
    }

    @Override
    @Transactional
    public void updatePriceByRefId(String assetRefId, BigDecimal price) {

        Asset asset = assetRepository.findByCorrelationId(assetRefId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ASSET_NOT_FOUND,
                        "Asset not found for reference: " + assetRefId
                ));

        MarketPrice mp = new MarketPrice();
        mp.setAssetId(asset.getId());
        mp.setPrice(price);
        mp.setAsOfDate(LocalDate.now());

        marketPriceRepository.save(mp);
    }

    @Override
    public BigDecimal getLatestPrice(Long assetId) {

        return marketPriceRepository
                .findTopByAssetIdOrderByAsOfDateDesc(assetId)
                .map(MarketPrice::getPrice)
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.MARKET_PRICE_NOT_FOUND,
                                "No market price found for assetId=" + assetId
                        )
                );
    }

	 
}
