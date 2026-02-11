package kane.rebalance.assig.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import kane.rebalance.assig.entity.UrlMapping;

public interface UrlRepository extends JpaRepository<UrlMapping, Long> {
	
    Optional<UrlMapping> findByShortKey(String shortKey);
}

