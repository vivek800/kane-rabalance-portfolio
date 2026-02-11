package kane.rebalance.assig.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import kane.rebalance.assig.entity.Asset;

public interface AssetRepository extends JpaRepository<Asset ,Long>{

	String findBySymbol(String symbol);
	Optional<Asset> findByCorrelationId(String correlationId);

    boolean existsBySymbol(String symbol);
}
