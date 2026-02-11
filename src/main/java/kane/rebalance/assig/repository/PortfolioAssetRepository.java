package kane.rebalance.assig.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import kane.rebalance.assig.entity.PortfolioAsset;

public interface PortfolioAssetRepository extends JpaRepository<PortfolioAsset ,Long>{

 
	List<PortfolioAsset> findAllByPortfolio_IdAndAsset_Id(Long portfolioId, Long assetId);

	List<PortfolioAsset> findAllByPortfolioId(Long portfolioId);
	Optional<PortfolioAsset> findByPortfolioIdAndAssetId(Long portfolioId, Long assetId);

}
