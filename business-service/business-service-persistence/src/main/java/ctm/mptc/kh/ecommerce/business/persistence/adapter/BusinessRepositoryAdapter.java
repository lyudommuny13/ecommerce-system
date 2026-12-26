package ctm.mptc.kh.ecommerce.business.persistence.adapter;

import ctm.mptc.kh.ecommerce.business.domain.entity.Business;
import ctm.mptc.kh.ecommerce.business.domain.entity.Product;
import ctm.mptc.kh.ecommerce.business.domain.port.output.BusinessRepository;
import ctm.mptc.kh.ecommerce.business.persistence.entity.BusinessEntity;
import ctm.mptc.kh.ecommerce.business.persistence.entity.BusinessIdEntity;
import ctm.mptc.kh.ecommerce.business.persistence.mapper.BusinessPersistenceMapper;
import ctm.mptc.kh.ecommerce.business.persistence.repository.BusinessJpaRepository;
import ctm.mptc.kh.ecommerce.persistence.exception.BusinessPersistenceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class BusinessRepositoryAdapter implements BusinessRepository {
    private final BusinessJpaRepository businessJpaRepository;
    private final BusinessPersistenceMapper businessPersistenceMapper;

    @Override
    public Optional<Business> findBusinessInformation(Business business) {
        List<UUID> businessProducts = businessPersistenceMapper.businessToBusinessProducts(business);

        List<BusinessEntity> businessEntities = businessJpaRepository.findByBusinessIdAndProductIdIn(
                business.getId().value(),
                businessProducts
        );

        return Optional.of(businessPersistenceMapper.businessEntityToBusiness(businessEntities));
    }

    @Override
    public Optional<Product> findProductForUpdate(UUID businessId, UUID productId) {
        return businessJpaRepository.findByBusinessIdAndProductIdForUpdate(businessId, productId)
                .map(businessPersistenceMapper::businessEntityToProduct);
    }

    @Override
    public void saveProductStock(UUID businessId, Product product) {
        BusinessIdEntity id = new BusinessIdEntity();
        id.setBusinessId(businessId);
        id.setProductId(product.getId().value());

        BusinessEntity entity = businessJpaRepository.findById(id)
                .orElseThrow(() -> new BusinessPersistenceException(
                        "Business product not found: businessId=" + businessId + ", productId=" + product.getId().value()));

        entity.setProductQuantity(product.getQuantity());
        entity.setProductAvailable(product.isAvailable());
        businessJpaRepository.save(entity);
    }
}
