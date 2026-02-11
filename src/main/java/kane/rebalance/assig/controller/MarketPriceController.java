package kane.rebalance.assig.controller;

import kane.rebalance.assig.service.MarketPriceService;
import kane.rebalance.assig.dto.ApiResponse;
import kane.rebalance.assig.dto.MarketPriceRequest;
import kane.rebalance.assig.dto.ResponseCode;
import kane.rebalance.assig.support.CorrelationIdSupplier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/market-price")
public class MarketPriceController {

    private final MarketPriceService marketPriceService;
    private final CorrelationIdSupplier correlationIdSupplier;

    public MarketPriceController(
            MarketPriceService marketPriceService,
            CorrelationIdSupplier correlationIdSupplier
    ) {
        this.marketPriceService = marketPriceService;
        this.correlationIdSupplier = correlationIdSupplier;
    }

    private String traceId() {
        return correlationIdSupplier.get();
    }

    @GetMapping("/{assetRefId}")
    public ResponseEntity<ApiResponse<BigDecimal>> getPrice(
            @PathVariable String assetRefId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.PRICE_FETCHED.name(),
                        "Market price fetched successfully",
                        marketPriceService.getLatestPriceByRefId(assetRefId),
                        traceId()
                )
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> setMarketPrice(
            @Valid @RequestBody MarketPriceRequest request
    ) {
        marketPriceService.updatePriceByRefId(
                request.assetRefId(),
                request.price()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        ResponseCode.PRICE_SET.name(),
                        "Market price set successfully",
                        null,
                        traceId()
                ));
    }
}
