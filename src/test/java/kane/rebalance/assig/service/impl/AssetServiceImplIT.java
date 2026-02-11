package kane.rebalance.assig.service.impl;

 import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import jakarta.transaction.Transactional;
import kane.rebalance.assig.dto.AssetRequestDTO;
import kane.rebalance.assig.dto.AssetResponseDTO;
import kane.rebalance.assig.entity.AssetClass;
import kane.rebalance.assig.service.AssetService;

@SpringBootTest
@ActiveProfiles("test")  
@Transactional
class AssetServiceImplIT {

    @Autowired
    private AssetService assetService;

    @Test
    void createAndFetchAsset_integrationTest() {
        AssetRequestDTO request =
                new AssetRequestDTO("AAPL", AssetClass.STOCK);

        assetService.createAsset(request);

        Page<AssetResponseDTO> page =
                assetService.getAllAssets(PageRequest.of(0, 10));

        assertEquals(1, page.getTotalElements());
        assertEquals("AAPL", page.getContent().get(0).symbol());
    }
}



