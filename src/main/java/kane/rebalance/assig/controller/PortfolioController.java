package kane.rebalance.assig.controller;

import kane.rebalance.assig.dto.AddAssetToPortfolioRequest;
import kane.rebalance.assig.dto.ApiResponse;
import kane.rebalance.assig.dto.TradeRequestDTO;
import kane.rebalance.assig.dto.UpdateTargetAllocationRequest;
import kane.rebalance.assig.dto.preview.PortfolioTradePreviewResponse;
import kane.rebalance.assig.dto.view.PortfolioSummaryResponse;
import kane.rebalance.assig.dto.view.PortfolioViewResponse;
import kane.rebalance.assig.entity.Portfolio;
import kane.rebalance.assig.entity.TaxLot;
import kane.rebalance.assig.service.PortfolioService;
import kane.rebalance.assig.support.CorrelationIdSupplier;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import kane.rebalance.assig.dto.ResponseCode;
import kane.rebalance.assig.dto.TradeCommand;


@RestController
@RequestMapping("/api/portfolio")
public class PortfolioController {

    private final PortfolioService portfolioService;
    private final CorrelationIdSupplier correlationIdSupplier;

    public PortfolioController(
            PortfolioService portfolioService,
            CorrelationIdSupplier correlationIdSupplier
    ) {
        this.portfolioService = portfolioService;
        this.correlationIdSupplier = correlationIdSupplier;
    }

    private String traceId() {
        return correlationIdSupplier.get();
    }

    
    @GetMapping
    public ResponseEntity<ApiResponse<List<PortfolioSummaryResponse>>> getAllPortfolios(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.PORTFOLIO_LIST.name(),
                        "Portfolios fetched successfully",
                        portfolioService.getAllPortfolios(page, size),
                        traceId()
                )
        );
    }


    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createPortfolio(
            @RequestParam String name
    ) {
        portfolioService.createPortfolio(name);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        ResponseCode.PORTFOLIO_CREATED.name(),
                        "Portfolio created successfully",
                        null,
                        traceId()
                ));
    }

    @PostMapping("/asset")
    public ResponseEntity<ApiResponse<Void>> addAssetToPortfolio(
            @Valid @RequestBody AddAssetToPortfolioRequest request
    ) {
        portfolioService.addAssetToPortfolioByCorrelation(
                request.portfolioRefId(),
                request.assetRefId(),
                request.targetAllocation()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        ResponseCode.ASSET_LINKED.name(),
                        "Asset linked to portfolio",
                        null,
                        traceId()
                ));
    }


    @PutMapping("/asset/target")
    public ResponseEntity<ApiResponse<Void>> updateTargetAllocation(
            @Valid @RequestBody UpdateTargetAllocationRequest request
    ) {
        portfolioService.updateTargetAllocationByCorrelation(
                request.portfolioRef(),
                request.assetRef(),
                request.targetAllocation()
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.TARGET_UPDATED.name(),
                        "Target allocation updated successfully",
                        null,
                        traceId()
                )
        );
    }


    @PostMapping("/trade")
    public ResponseEntity<ApiResponse<Void>> trade(
            @Valid @RequestBody TradeCommand request
    ) {
        portfolioService.executeTradeByCorrelation(
                request.portfolioRefId(),
                request.assetRefId(),
                request.trade()
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.TRADE_EXECUTED.name(),
                        request.trade().getTradeType() + " executed successfully",
                        null,
                        traceId()
                )
        );
    }


    @GetMapping("/view")
    public ResponseEntity<ApiResponse<PortfolioViewResponse>> viewPortfolio(
            @RequestParam String portfolioRefId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.PORTFOLIO_VIEW.name(),
                        "Portfolio details fetched successfully",
                        portfolioService.getPortfolioViewByCorrelationId(portfolioRefId),
                        traceId()
                )
        );
    }

    @GetMapping("/trade/preview")
    public ResponseEntity<ApiResponse<PortfolioTradePreviewResponse>> previewTrades(
            @RequestParam String portfolioRefId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.TRADE_PREVIEW.name(),
                        "Trade preview generated successfully",
                        portfolioService.previewTradesByCorrelationId(portfolioRefId),
                        traceId()
                )
        );
    }
}
