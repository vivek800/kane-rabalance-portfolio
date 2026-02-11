package kane.rebalance.assig.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.persistence.*;

@Entity
@Table(name = "realized_gain")
public class RealizedGain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long taxLotId;
    private Long tradeOrderId;

    @Column(precision = 19, scale = 4)
    private BigDecimal quantitySold;

    @Column(precision = 19, scale = 4)
    private BigDecimal buyPrice;

    @Column(precision = 19, scale = 4)
    private BigDecimal sellPrice;

    @Column(precision = 19, scale = 4)
    private BigDecimal realizedPnL;

    private boolean shortTerm;

    private LocalDate tradeDate;

    // ---- JPA requires no-arg constructor ----
    protected RealizedGain() {}

    // ---- Full constructor ----
    public RealizedGain(Long taxLotId,
                        Long tradeOrderId,
                        BigDecimal quantitySold,
                        BigDecimal buyPrice,
                        BigDecimal sellPrice,
                        BigDecimal realizedPnL,
                        boolean shortTerm,
                        LocalDate tradeDate) {
        this.taxLotId = taxLotId;
        this.tradeOrderId = tradeOrderId;
        this.quantitySold = quantitySold;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
        this.realizedPnL = realizedPnL;
        this.shortTerm = shortTerm;
        this.tradeDate = tradeDate;
    }

    // ---- Getters & Setters ----
    public Long getId() { return id; }
    public Long getTaxLotId() { return taxLotId; }
    public void setTaxLotId(Long taxLotId) { this.taxLotId = taxLotId; }

    public Long getTradeOrderId() { return tradeOrderId; }
    public void setTradeOrderId(Long tradeOrderId) { this.tradeOrderId = tradeOrderId; }

    public BigDecimal getQuantitySold() { return quantitySold; }
    public void setQuantitySold(BigDecimal quantitySold) { this.quantitySold = quantitySold; }

    public BigDecimal getBuyPrice() { return buyPrice; }
    public void setBuyPrice(BigDecimal buyPrice) { this.buyPrice = buyPrice; }

    public BigDecimal getSellPrice() { return sellPrice; }
    public void setSellPrice(BigDecimal sellPrice) { this.sellPrice = sellPrice; }

    public BigDecimal getRealizedPnL() { return realizedPnL; }
    public void setRealizedPnL(BigDecimal realizedPnL) { this.realizedPnL = realizedPnL; }

    public boolean isShortTerm() { return shortTerm; }
    public void setShortTerm(boolean shortTerm) { this.shortTerm = shortTerm; }

    public LocalDate getTradeDate() { return tradeDate; }
    public void setTradeDate(LocalDate tradeDate) { this.tradeDate = tradeDate; }
}
