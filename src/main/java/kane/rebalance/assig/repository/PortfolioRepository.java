package kane.rebalance.assig.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kane.rebalance.assig.entity.Portfolio;
import kane.rebalance.assig.entity.PortfolioAsset;

public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    Optional<Portfolio> findByCorrelationId(String correlationId);

    @Query("""
        SELECT pa.asset.id
        FROM PortfolioAsset pa
        WHERE pa.portfolio.id = :portfolioId
    """)
    List<Long> getAssetIds(@Param("portfolioId") Long portfolioId);

     
    @Query("""
        SELECT COALESCE(SUM(t.quantity * mp.price), 0)
        FROM TaxLot t
        JOIN MarketPrice mp ON mp.assetId = t.assetId
        WHERE t.portfolioId = :portfolioId
          AND mp.asOfDate = (
              SELECT MAX(m2.asOfDate)
              FROM MarketPrice m2
              WHERE m2.assetId = mp.assetId
          )
    """)
    BigDecimal calculateTotalMarketValue(@Param("portfolioId") Long portfolioId);

     
    @Query("""
        SELECT COALESCE(SUM(t.quantity * mp.price), 0)
        FROM TaxLot t
        JOIN MarketPrice mp ON mp.assetId = t.assetId
        WHERE t.portfolioId = :portfolioId
          AND t.assetId = :assetId
          AND mp.asOfDate = (
              SELECT MAX(m2.asOfDate)
              FROM MarketPrice m2
              WHERE m2.assetId = mp.assetId
          )
    """)
    BigDecimal calculateAssetMarketValue(
            @Param("portfolioId") Long portfolioId,
            @Param("assetId") Long assetId
    );

    @Query("""
        SELECT pa.targetAllocation
        FROM PortfolioAsset pa
        WHERE pa.portfolio.id = :portfolioId
          AND pa.asset.id = :assetId
    """)
    BigDecimal getTargetAllocation(
            @Param("portfolioId") Long portfolioId,
            @Param("assetId") Long assetId
    );

	Optional<PortfolioAsset> findByName(String name);
}
