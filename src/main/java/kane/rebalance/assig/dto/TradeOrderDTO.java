package kane.rebalance.assig.dto;

import kane.rebalance.assig.entity.TradeOrder;
import java.math.BigDecimal;

public class TradeOrderDTO {

    private Long portfolioId;
    private Long assetId;
    private String tradeType;
    private BigDecimal quantity;
    private BigDecimal realizedPnL;

    public Long getPortfolioId() {
        return portfolioId;
    }

    public void setPortfolioId(Long portfolioId) {
        this.portfolioId = portfolioId;
    }

    public Long getAssetId() {
        return assetId;
    }

    public void setAssetId(Long assetId) {
        this.assetId = assetId;
    }

    public String getTradeType() {
        return tradeType;
    }

    public void setTradeType(String tradeType) {
        this.tradeType = tradeType;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getRealizedPnL() {
        return realizedPnL;
    }

    public void setRealizedPnL(BigDecimal realizedPnL) {
        this.realizedPnL = realizedPnL;
    }

     
    public static TradeOrderDTO from(TradeOrder order) {
        TradeOrderDTO dto = new TradeOrderDTO();
        dto.setPortfolioId(order.getPortfolioId());
        dto.setAssetId(order.getAssetId());
        dto.setTradeType(order.getTradeType().name());
        dto.setQuantity(order.getQuantity());
        dto.setRealizedPnL(order.getRealizedPnL());
        return dto;
    }
}
