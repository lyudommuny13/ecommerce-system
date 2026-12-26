package ctm.mptc.kh.ecommerce.business.domain.port.output;

import ctm.mptc.kh.ecommerce.business.domain.entity.Business;
import ctm.mptc.kh.ecommerce.business.domain.entity.Product;

import java.util.Optional;
import java.util.UUID;

public interface BusinessRepository {
    Optional<Business> findBusinessInformation(Business business);

    Optional<Product> findProductForUpdate(UUID uuid, UUID uuid1);

    void saveProductStock(UUID uuid, Product product);
}
