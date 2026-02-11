package kane.rebalance.assig.service.impl;

import kane.rebalance.assig.entity.Asset;
import kane.rebalance.assig.repository.AssetRepository;
import kane.rebalance.assig.service.AssetService;
import kane.rebalance.assig.dto.AssetRequestDTO;
import kane.rebalance.assig.dto.AssetResponseDTO;
import kane.rebalance.assig.exception.BusinessException;
import kane.rebalance.assig.dto.ErrorCode;
import org.springframework.data.domain.Page;

 import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AssetServiceImpl implements AssetService {

    private final AssetRepository assetRepository;

    public AssetServiceImpl(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    @Override
    public void createAsset(AssetRequestDTO request) {

        if (assetRepository.existsBySymbol(request.symbol())) {
            throw new BusinessException(
                    ErrorCode.ASSET_ALREADY_EXISTS,
                    "Asset with symbol '" + request.symbol() + "' already exists"
            );
        }

        Asset asset = new Asset();
        asset.setSymbol(request.symbol());
        asset.setAssetClass(request.assetClass());
        asset.setCorrelationId(UUID.randomUUID().toString());

        assetRepository.save(asset);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AssetResponseDTO> getAllAssets(Pageable pageable) {

        Page<Asset> assetPage = assetRepository.findAll(pageable);

        return assetPage.map(a -> new AssetResponseDTO(
                a.getSymbol(),
                a.getAssetClass().name(),
                a.getCorrelationId()
        ));
    }



    @Override
    @Transactional(readOnly = true)
    public AssetResponseDTO getAssetByCorrelationId(String correlationId) {

        Asset asset = assetRepository.findByCorrelationId(correlationId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ASSET_NOT_FOUND,
                        "Asset not found for reference: " + correlationId
                ));

        return new AssetResponseDTO(
                asset.getSymbol(),
                asset.getAssetClass().name(),
                asset.getCorrelationId()
        );
    }

    @Override
    public void updateAsset(String correlationId, AssetRequestDTO request) {

        Asset asset = assetRepository.findByCorrelationId(correlationId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ASSET_NOT_FOUND,
                        "Asset not found for reference: " + correlationId
                ));

        asset.setSymbol(request.symbol());
        asset.setAssetClass(request.assetClass());
    }

    @Override
    public void deleteAsset(String correlationId) {

        Asset asset = assetRepository.findByCorrelationId(correlationId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ASSET_NOT_FOUND,
                        "Asset not found for reference: " + correlationId
                ));

        assetRepository.delete(asset);
    }
}
