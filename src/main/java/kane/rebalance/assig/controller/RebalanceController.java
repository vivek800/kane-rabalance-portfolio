package kane.rebalance.assig.controller;

import kane.rebalance.assig.dto.ApiResponse;
import kane.rebalance.assig.dto.RebalancePreview.RebalancePreviewResponse;
import kane.rebalance.assig.dto.RebalanceRequestDTO;
import kane.rebalance.assig.dto.TradeOrderDTO;
import kane.rebalance.assig.dto.ResponseCode;
import kane.rebalance.assig.entity.TradeOrder;
import kane.rebalance.assig.service.RebalanceService;
import kane.rebalance.assig.support.CorrelationIdSupplier;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rebalance")
public class RebalanceController {

    private final RebalanceService rebalanceService;
    private final CorrelationIdSupplier correlationIdSupplier;

    public RebalanceController(
            RebalanceService rebalanceService,
            CorrelationIdSupplier correlationIdSupplier
    ) {
        this.rebalanceService = rebalanceService;
        this.correlationIdSupplier = correlationIdSupplier;
    }

    private String traceId() {
        return correlationIdSupplier.get();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> rebalance(
            @RequestParam String portfolioRefId
    ) {
        String rebalanceRefId = rebalanceService.executeRebalance(portfolioRefId);

        return ResponseEntity.accepted().body(
                ApiResponse.success(
                        ResponseCode.REBALANCE_INITIATED.name(),
                        "Rebalance initiated",
                        null,
                        rebalanceRefId
                )
        );
    }

    @GetMapping("/preview")
    public ResponseEntity<ApiResponse<RebalancePreviewResponse>> preview(
            @RequestParam String portfolioRefId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.REBALANCE_PREVIEW.name(),
                        "Preview generated",
                        rebalanceService.previewRebalance(portfolioRefId),
                        traceId()
                )
        );
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<TradeOrderDTO>>> orders(
            @RequestParam String portfolioRefId
    ) {
        List<TradeOrderDTO> orders =
                rebalanceService.getTradeOrders(portfolioRefId)
                        .stream()
                        .map(TradeOrderDTO::from)
                        .toList();

        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.TRADE_ORDERS_RETRIEVED.name(),
                        "Orders fetched",
                        orders,
                        traceId()
                )
        );
    }
}
