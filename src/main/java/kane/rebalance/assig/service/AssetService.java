package kane.rebalance.assig.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import kane.rebalance.assig.dto.AssetRequestDTO;
import kane.rebalance.assig.dto.AssetResponseDTO;

public interface AssetService {

    void createAsset(AssetRequestDTO request);

    Page<AssetResponseDTO> getAllAssets(Pageable pageable);

    AssetResponseDTO getAssetByCorrelationId(String correlationId);

    void updateAsset(String correlationId, AssetRequestDTO request);

    void deleteAsset(String correlationId);
}
