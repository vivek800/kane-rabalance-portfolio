//package kane.rebalance.assig.dto;
//
//import java.math.BigDecimal;
//import java.util.List;
//
//import kane.rebalance.assig.entity.TradeType;
//
//public record TradeResult(
//        TradeType tradeType,
//        BigDecimal quantity,
//        BigDecimal executionPrice,
//        BigDecimal realizedPnL,
//        List<TaxLotImpact> impactedLots
//) {
//    public static TradeResult executed(
//            TradeType type,
//            BigDecimal qty,
//            BigDecimal price
//    ) {
//        return new TradeResult(type, qty, price, null, List.of());
//    }
//}
