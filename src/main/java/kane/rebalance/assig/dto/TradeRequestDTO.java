package kane.rebalance.assig.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import kane.rebalance.assig.entity.TradeType;

public class TradeRequestDTO {

    private TradeType tradeType;   
    private BigDecimal quantity;
    private BigDecimal price;      
    private LocalDate tradeDate;    

    public TradeType getTradeType() {
        return tradeType;
    }

    public void setTradeType(TradeType tradeType) {
        this.tradeType = tradeType;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public LocalDate getTradeDate() {
        return tradeDate;
    }

    public void setTradeDate(LocalDate tradeDate) {
        this.tradeDate = tradeDate;
    }
}
