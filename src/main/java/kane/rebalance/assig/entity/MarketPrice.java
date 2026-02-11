package kane.rebalance.assig.entity;

 
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "market_price",
       indexes = {
           @Index(name = "idx_market_price_asset_date",
                  columnList = "asset_id, as_of_date DESC")
       })
public class MarketPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "asset_id", nullable = false)
    private Long assetId;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    @Column(name = "as_of_date", nullable = false)
    private LocalDate asOfDate;

    public MarketPrice() {}

    public MarketPrice(Long assetId, BigDecimal price, LocalDate asOfDate) {
        this.assetId = assetId;
        this.price = price;
        this.asOfDate = asOfDate;
    }

    public Long getAssetId() {
        return assetId;
    }

    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setAssetId(Long assetId) {
		this.assetId = assetId;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public void setAsOfDate(LocalDate asOfDate) {
		this.asOfDate = asOfDate;
	}

	public BigDecimal getPrice() {
        return price;
    }

    public LocalDate getAsOfDate() {
        return asOfDate;
    }
}
