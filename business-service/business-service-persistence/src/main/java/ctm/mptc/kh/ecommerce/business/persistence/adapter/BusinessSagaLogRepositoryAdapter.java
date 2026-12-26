package ctm.mptc.kh.ecommerce.business.persistence.adapter;

import ctm.mptc.kh.ecommerce.business.domain.port.output.BusinessSagaLogRepository;
import ctm.mptc.kh.ecommerce.business.persistence.entity.BusinessSagaLogEntity;
import ctm.mptc.kh.ecommerce.business.persistence.entity.BusinessSagaLogIdEntity;
import ctm.mptc.kh.ecommerce.business.persistence.repository.BusinessSagaLogJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class BusinessSagaLogRepositoryAdapter implements BusinessSagaLogRepository {
    private final BusinessSagaLogJpaRepository sagaLogJpaRepository;

    @Override
    public Optional<String> findStatus(UUID orderId, String action) {
        return sagaLogJpaRepository.findById(new BusinessSagaLogIdEntity(orderId, action))
                .map(BusinessSagaLogEntity::getStatus);
    }

    @Override
    public void saveStatus(UUID orderId, String action, String status) {
        BusinessSagaLogEntity entity = new BusinessSagaLogEntity();
        entity.setOrderId(orderId);
        entity.setAction(action);
        entity.setStatus(status);
        entity.setUpdatedAt(Instant.now());
        sagaLogJpaRepository.save(entity);
    }
}
