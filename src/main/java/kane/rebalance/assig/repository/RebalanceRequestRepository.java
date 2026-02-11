package kane.rebalance.assig.repository;

import kane.rebalance.assig.entity.RebalanceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RebalanceRequestRepository extends JpaRepository<RebalanceRequest, Long> {
    RebalanceRequest findByCorrelationId(String correlationId);
}

