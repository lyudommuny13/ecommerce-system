package ctm.mptc.kh.ecommerce.business.persistence.repository;

import ctm.mptc.kh.ecommerce.business.persistence.entity.BusinessSagaLogEntity;
import ctm.mptc.kh.ecommerce.business.persistence.entity.BusinessSagaLogIdEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessSagaLogJpaRepository extends JpaRepository<BusinessSagaLogEntity, BusinessSagaLogIdEntity> {
}
