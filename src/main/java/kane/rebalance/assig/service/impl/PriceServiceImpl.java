package kane.rebalance.assig.service.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import kane.rebalance.assig.entity.MarketPrice;
import kane.rebalance.assig.repository.MarketPriceRepository;
import kane.rebalance.assig.service.PriceService;

@Service
public class PriceServiceImpl implements PriceService {

    private final MarketPriceRepository repo;

    public PriceServiceImpl(MarketPriceRepository repo) {
        this.repo = repo;
    }

    @Override
    public BigDecimal getCurrentPrice(Long assetId) {
        return repo.findTopByAssetIdOrderByAsOfDateDesc(assetId)
                   .map(MarketPrice::getPrice)
                   .orElseThrow(() -> new RuntimeException("No price found"));
    }
}
