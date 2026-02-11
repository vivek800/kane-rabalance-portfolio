package kane.rebalance.assig.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "trade_order")
public class TradeOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "portfolio_id", nullable = false)
    private Long portfolioId;

    @Column(name = "asset_id", nullable = false)
    private Long assetId;

    @Enumerated(EnumType.STRING)
    @Column(name = "trade_type", nullable = false)
    private TradeType tradeType;

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal quantity;

    @Column(name = "realized_pnl", precision = 19, scale = 4)
    private BigDecimal realizedPnL;

    @Column(name = "execution_price", precision = 19, scale = 4)
    private BigDecimal executionPrice;

    @Column(name = "correlation_id", length = 64)
    private String correlationId;

    protected TradeOrder() {}

    private TradeOrder(Builder builder) {
        this.portfolioId = builder.portfolioId;
        this.assetId = builder.assetId;
        this.tradeType = builder.tradeType;
        this.quantity = builder.quantity;
        this.realizedPnL = builder.realizedPnL;
        this.executionPrice = builder.executionPrice;
        this.correlationId = builder.correlationId;
    }

   
    public Long getId() { return id; }
    public Long getPortfolioId() { return portfolioId; }
    public Long getAssetId() { return assetId; }
    public TradeType getTradeType() { return tradeType; }
    public BigDecimal getQuantity() { return quantity; }
    public BigDecimal getRealizedPnL() { return realizedPnL; }
    public BigDecimal getExecutionPrice() { return executionPrice; }
    public String getCorrelationId() { return correlationId; }

    
    public void setRealizedPnL(BigDecimal realizedPnL) {
        this.realizedPnL = realizedPnL;
    }

   
    public static class Builder {
        private Long portfolioId;
        private Long assetId;
        private TradeType tradeType;
        private BigDecimal quantity;
        private BigDecimal realizedPnL;
        private BigDecimal executionPrice;
        private String correlationId;

        public Builder portfolioId(Long portfolioId) {
            this.portfolioId = portfolioId; return this;
        }

        public Builder assetId(Long assetId) {
            this.assetId = assetId; return this;
        }

        public Builder tradeType(TradeType tradeType) {
            this.tradeType = tradeType; return this;
        }

        public Builder quantity(BigDecimal quantity) {
            this.quantity = quantity; return this;
        }

        public Builder realizedPnL(BigDecimal realizedPnL) {
            this.realizedPnL = realizedPnL; return this;
        }

        public Builder executionPrice(BigDecimal executionPrice) {
            this.executionPrice = executionPrice; return this;
        }

        public Builder correlationId(String correlationId) {
            this.correlationId = correlationId; return this;
        }

        public TradeOrder build() {
            return new TradeOrder(this);
        }
    }
}
