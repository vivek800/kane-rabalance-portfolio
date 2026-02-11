package kane.rebalance.assig.repository;

import kane.rebalance.assig.entity.TaxLot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaxLotRepository extends JpaRepository<TaxLot, Long> {

    
    List<TaxLot> findByAssetId(Long assetId);

    List<TaxLot> findByAssetIdAndShortTermTrue(Long assetId);

	List<TaxLot> findByPortfolioIdAndAssetId(Long portfolioId, Long assetId);

	List<TaxLot> findByPortfolioIdAndAssetIdOrderByBuyDateAsc(Long portfolioId, Long assetId);

		 @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END " +
		        "FROM TaxLot t " +
		        "WHERE t.assetId = :assetId " +
		        "AND t.buyDate BETWEEN :from AND :to")
		 boolean existsPurchaseWithinWindow(
		         @Param("assetId") Long assetId,
		         @Param("from") LocalDate from,
		         @Param("to") LocalDate to
		 );
}