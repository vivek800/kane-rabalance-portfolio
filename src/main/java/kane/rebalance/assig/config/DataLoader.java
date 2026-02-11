package kane.rebalance.assig.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

import kane.rebalance.assig.entity.Asset;
import kane.rebalance.assig.entity.AssetClass;
import kane.rebalance.assig.repository.AssetRepository;
import kane.rebalance.assig.support.CorrelationIdSupplier;

@Component
public class DataLoader implements CommandLineRunner {

    private final AssetRepository assetRepository;
    private final CorrelationIdSupplier correlationIdSupplier;

    public DataLoader(AssetRepository assetRepository,
                      CorrelationIdSupplier correlationIdSupplier) {

        this.assetRepository = assetRepository;
        this.correlationIdSupplier = correlationIdSupplier;
    }

    @Override
    public void run(String... args) {

         
        if (assetRepository.count() == 0) {

            List<Asset> assets = List.of(
                new Asset("AAPL",    AssetClass.STOCK),
                new Asset("GOOG",    AssetClass.STOCK),
                new Asset("MSFT",    AssetClass.STOCK),
                new Asset("AMZN",    AssetClass.STOCK),
                new Asset("TSLA",    AssetClass.STOCK),

                new Asset("BND",     AssetClass.BOND),
                new Asset("TBILL",   AssetClass.BOND),
                new Asset("CORPBD",  AssetClass.BOND),

                new Asset("CASHUSD", AssetClass.CASH),
                new Asset("CASHINR", AssetClass.CASH)
            );

             assets.forEach(a -> a.setCorrelationId(correlationIdSupplier.get()));

            assetRepository.saveAll(assets);
        }

        System.out.println("===== ASSETS LOADED =====");
        assetRepository.findAll().forEach(a ->
            System.out.println(
                "Asset=" + a.getSymbol() +
                " | Class=" + a.getAssetClass() +
                " | CorrelationId=" + a.getCorrelationId()
            )
        );
    }
}
