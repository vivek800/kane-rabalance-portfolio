package kane.rebalance.assig.service.impl;

import kane.rebalance.assig.entity.Asset;
import kane.rebalance.assig.entity.AssetClass;
import kane.rebalance.assig.repository.AssetRepository;
import kane.rebalance.assig.dto.AssetRequestDTO;
import kane.rebalance.assig.dto.AssetResponseDTO;
import kane.rebalance.assig.exception.BusinessException;
import kane.rebalance.assig.dto.ErrorCode;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssetServiceImplTest {

    @Mock
    private AssetRepository assetRepository;

    @InjectMocks
    private AssetServiceImpl assetService;

    // ========================= createAsset =========================

    @Test
    void createAsset_whenSymbolNotExists_shouldSaveAsset() {
        AssetRequestDTO request =
                new AssetRequestDTO("AAPL", AssetClass.STOCK);

        when(assetRepository.existsBySymbol("AAPL")).thenReturn(false);

        assetService.createAsset(request);

        verify(assetRepository).save(any(Asset.class));
    }

    @Test
    void createAsset_whenSymbolExists_shouldThrowException() {
        AssetRequestDTO request =
                new AssetRequestDTO("AAPL", AssetClass.STOCK);

        when(assetRepository.existsBySymbol("AAPL")).thenReturn(true);

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> assetService.createAsset(request)
        );

        assertEquals(ErrorCode.ASSET_ALREADY_EXISTS, ex.getErrorCode());
        verify(assetRepository, never()).save(any());
    }

    // ========================= getAllAssets =========================

    @Test
    void getAllAssets_shouldReturnPageOfAssets() {
        Asset asset = new Asset();
        asset.setSymbol("AAPL");
        asset.setAssetClass(AssetClass.STOCK);
        asset.setCorrelationId("corr-1");

        Pageable pageable = PageRequest.of(0, 10);
        Page<Asset> assetPage = new PageImpl<>(List.of(asset));

        when(assetRepository.findAll(pageable)).thenReturn(assetPage);

        Page<AssetResponseDTO> result = assetService.getAllAssets(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("AAPL", result.getContent().get(0).symbol());
        assertEquals("STOCK", result.getContent().get(0).assetClass());
        assertEquals("corr-1", result.getContent().get(0).correlationId());
    }

 
    @Test
    void getAssetByCorrelationId_whenFound_shouldReturnDTO() {
        Asset asset = new Asset();
        asset.setSymbol("AAPL");
        asset.setAssetClass(AssetClass.STOCK);
        asset.setCorrelationId("corr-1");

        when(assetRepository.findByCorrelationId("corr-1"))
                .thenReturn(Optional.of(asset));

        AssetResponseDTO response =
                assetService.getAssetByCorrelationId("corr-1");

        assertEquals("AAPL", response.symbol());
        assertEquals("STOCK", response.assetClass());
        assertEquals("corr-1", response.correlationId());
    }

    @Test
    void getAssetByCorrelationId_whenNotFound_shouldThrowException() {
        when(assetRepository.findByCorrelationId("corr-1"))
                .thenReturn(Optional.empty());

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> assetService.getAssetByCorrelationId("corr-1")
        );

        assertEquals(ErrorCode.ASSET_NOT_FOUND, ex.getErrorCode());
    }

    

    @Test
    void updateAsset_whenFound_shouldUpdateFields() {
        Asset asset = new Asset();
        asset.setSymbol("AAPL");
        asset.setAssetClass(AssetClass.STOCK);
        asset.setCorrelationId("corr-1");

        AssetRequestDTO request =
                new AssetRequestDTO("GOOG", AssetClass.BOND);

        when(assetRepository.findByCorrelationId("corr-1"))
                .thenReturn(Optional.of(asset));

        assetService.updateAsset("corr-1", request);

        assertEquals("GOOG", asset.getSymbol());
        assertEquals(AssetClass.BOND, asset.getAssetClass());
    }

    @Test
    void updateAsset_whenNotFound_shouldThrowException() {
        AssetRequestDTO request =
                new AssetRequestDTO("GOOG", AssetClass.BOND);

        when(assetRepository.findByCorrelationId("corr-1"))
                .thenReturn(Optional.empty());

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> assetService.updateAsset("corr-1", request)
        );

        assertEquals(ErrorCode.ASSET_NOT_FOUND, ex.getErrorCode());
    }

    // ========================= deleteAsset =========================

    @Test
    void deleteAsset_whenFound_shouldDelete() {
        Asset asset = new Asset();
        asset.setSymbol("AAPL");
        asset.setAssetClass(AssetClass.STOCK);
        asset.setCorrelationId("corr-1");

        when(assetRepository.findByCorrelationId("corr-1"))
                .thenReturn(Optional.of(asset));

        assetService.deleteAsset("corr-1");

        verify(assetRepository).delete(asset);
    }

    @Test
    void deleteAsset_whenNotFound_shouldThrowException() {
        when(assetRepository.findByCorrelationId("corr-1"))
                .thenReturn(Optional.empty());

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> assetService.deleteAsset("corr-1")
        );

        assertEquals(ErrorCode.ASSET_NOT_FOUND, ex.getErrorCode());
        verify(assetRepository, never()).delete(any());
    }
}
