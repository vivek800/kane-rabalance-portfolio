package kane.rebalance.assig.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "portfolio_asset")
public class PortfolioAsset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "portfolio_id", nullable = false)
    private Portfolio portfolio;

    @ManyToOne
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "current_allocation")
    private BigDecimal currentAllocation;

    @Column(name = "target_allocation")
    private BigDecimal targetAllocation;

     public PortfolioAsset() {}

    
    public PortfolioAsset(Portfolio portfolio, Asset asset, BigDecimal currentAllocation, BigDecimal targetAllocation) {
        this.portfolio = portfolio;
        this.asset = asset;
        this.currentAllocation = currentAllocation;
        this.targetAllocation = targetAllocation;
    }

    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Portfolio getPortfolio() { return portfolio; }
    public void setPortfolio(Portfolio portfolio) { this.portfolio = portfolio; }

    public Asset getAsset() { return asset; }
    public void setAsset(Asset asset) { this.asset = asset; }

    public BigDecimal getCurrentAllocation() { return currentAllocation; }
    public void setCurrentAllocation(BigDecimal currentAllocation) { this.currentAllocation = currentAllocation; }

    public BigDecimal getTargetAllocation() { return targetAllocation; }
    public void setTargetAllocation(BigDecimal targetAllocation) { this.targetAllocation = targetAllocation; }

 
}
