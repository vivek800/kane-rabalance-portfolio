package kane.rebalance.assig.controller;

import kane.rebalance.assig.dto.ApiResponse;
import kane.rebalance.assig.dto.AssetRequestDTO;
import kane.rebalance.assig.dto.AssetResponseDTO;
import kane.rebalance.assig.dto.ResponseCode;
import kane.rebalance.assig.service.AssetService;
import kane.rebalance.assig.support.CorrelationIdSupplier;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetService assetService;
    private final CorrelationIdSupplier correlationIdSupplier;

    public AssetController(
            AssetService assetService,
            CorrelationIdSupplier correlationIdSupplier
    ) {
        this.assetService = assetService;
        this.correlationIdSupplier = correlationIdSupplier;
    }

    private String traceId() {
        return correlationIdSupplier.get();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createAsset(
            @Valid @RequestBody AssetRequestDTO request
    ) {
        assetService.createAsset(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        ResponseCode.ASSET_CREATED.name(),
                        "Asset created successfully",
                        null,
                        traceId()
                ));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<AssetResponseDTO>>> getAllAssets(Pageable pageable) {

        Page<AssetResponseDTO> assetsPage = assetService.getAllAssets(pageable);

        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.ASSET_LIST.name(),
                        "Assets fetched successfully",
                        assetsPage,
                        traceId()
                )
        );
    }



    @GetMapping("/{assetCorrelationId}")
    public ResponseEntity<ApiResponse<AssetResponseDTO>> getAsset(
            @PathVariable String assetCorrelationId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.ASSET_DETAIL.name(),
                        "Asset fetched successfully",
                        assetService.getAssetByCorrelationId(assetCorrelationId),
                        traceId()
                )
        );
    }

    @PutMapping("/{assetCorrelationId}")
    public ResponseEntity<ApiResponse<Void>> updateAsset(
            @PathVariable String assetCorrelationId,
            @RequestBody AssetRequestDTO request
    ) {
        assetService.updateAsset(assetCorrelationId, request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.ASSET_UPDATED.name(),
                        "Asset updated successfully",
                        null,
                        traceId()
                )
        );
    }

    @DeleteMapping("/{assetCorrelationId}")
    public ResponseEntity<ApiResponse<Void>> deleteAsset(
            @PathVariable String assetCorrelationId
    ) {
        assetService.deleteAsset(assetCorrelationId);

        return ResponseEntity.ok(
                ApiResponse.success(
                        ResponseCode.ASSET_DELETED.name(),
                        "Asset deleted successfully",
                        null,
                        traceId()
                )
        );
    }
}
