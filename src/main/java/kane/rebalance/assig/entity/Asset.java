package kane.rebalance.assig.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "asset")
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "symbol", nullable = false, unique = true)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(name = "asset_class", nullable = false)
    private AssetClass assetClass;

    @Column(name = "correlation_id")
    private String correlationId;

    public Asset() {
    }

    public Asset(String symbol, AssetClass assetClass) {
        this.symbol = symbol;
        this.assetClass = assetClass;
    }

    public Long getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public AssetClass getAssetClass() {
        return assetClass;
    }

    public void setId(Long id) {
		this.id = id;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public void setAssetClass(AssetClass assetClass) {
		this.assetClass = assetClass;
	}

	public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    @Override
    public String toString() {
        return "Asset{id=" + id +
                ", symbol='" + symbol + '\'' +
                ", assetClass=" + assetClass +
                ", correlationId='" + correlationId + '\'' +
                '}';
    }
}
