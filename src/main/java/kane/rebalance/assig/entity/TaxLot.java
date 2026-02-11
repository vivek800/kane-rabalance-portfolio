package kane.rebalance.assig.entity;

 
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tax_lot",
       indexes = {
           @Index(name = "idx_tax_lot_portfolio_asset_date",
                  columnList = "portfolio_id, asset_id, buy_date")
       })
@Data
public class TaxLot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "portfolio_id", nullable = false)
    private Long portfolioId;

    @Column(name = "asset_id", nullable = false)
    private Long assetId;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal quantity;

    @Column(name = "buy_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal buyPrice;

    @Column(name = "buy_date", nullable = false)
    private LocalDate buyDate;

    @Column(name = "short_term", nullable = false)
    private boolean shortTerm;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal realizedPnL;
    protected TaxLot() {}

    public TaxLot(Long portfolioId, Long assetId, BigDecimal quantity,
            BigDecimal buyPrice, LocalDate buyDate, boolean shortTerm) {
  this.portfolioId = portfolioId;
  this.assetId = assetId;
  this.quantity = quantity;
  this.buyPrice = buyPrice;
  this.buyDate = buyDate;
  this.shortTerm = shortTerm;
}

    public TaxLot(TaxLot other) {
        this.id = other.id;
        this.portfolioId = other.portfolioId;
        this.assetId = other.assetId;
        this.quantity = other.quantity;
        this.buyPrice = other.buyPrice;
        this.buyDate = other.buyDate;
        this.shortTerm = other.shortTerm;
    }
    
    public Long getId() {
        return id;
    }

    public Long getPortfolioId() {
        return portfolioId;
    }

    public Long getAssetId() {
        return assetId;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getBuyPrice() {
        return buyPrice;
    }

    public LocalDate getBuyDate() {
        return buyDate;
    }
    public boolean isShortTerm() {
        return shortTerm;
    }

    public void setQuantity(BigDecimal qtyToUse) {
        this.quantity = qtyToUse;
    }
    public BigDecimal getRealizedPnL() { return realizedPnL; }
    public void setRealizedPnL(BigDecimal realizedPnL) { this.realizedPnL = realizedPnL; }
	 
}
