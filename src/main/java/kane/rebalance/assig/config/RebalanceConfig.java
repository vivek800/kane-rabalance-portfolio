package kane.rebalance.assig.config;

import java.math.BigDecimal;

 
public class RebalanceConfig {
	private static final RebalanceConfig INSTANCE = new RebalanceConfig();
	   
	private final BigDecimal driftThreshold = new BigDecimal("0.05");
   
	private final BigDecimal minTradeAmount = new BigDecimal("100.00");
   
	private final int washSaleDays = 30;
   
	private RebalanceConfig() {}
   
	public static RebalanceConfig getInstance() { return INSTANCE; }
   
	public BigDecimal driftThreshold() { return driftThreshold; }
   
	public BigDecimal minTradeAmount() { return minTradeAmount; }
   
	public int washSaleDays() { return washSaleDays; }
}
