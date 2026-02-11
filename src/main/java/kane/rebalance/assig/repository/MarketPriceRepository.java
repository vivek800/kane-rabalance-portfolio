package kane.rebalance.assig.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import kane.rebalance.assig.entity.MarketPrice;

@Repository
public interface MarketPriceRepository extends JpaRepository<MarketPrice, Long> {

     
    Optional<MarketPrice> findTopByAssetIdOrderByAsOfDateDesc(Long assetId);
}
