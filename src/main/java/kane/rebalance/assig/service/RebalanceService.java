package kane.rebalance.assig.service;

import kane.rebalance.assig.dto.RebalancePreview.RebalancePreviewResponse;
import kane.rebalance.assig.entity.TradeOrder;

import java.util.List;

public interface RebalanceService {

    String executeRebalance(String portfolioRefId);

    RebalancePreviewResponse previewRebalance(String portfolioRefId);

    List<TradeOrder> getTradeOrders(String portfolioRefId);
}
