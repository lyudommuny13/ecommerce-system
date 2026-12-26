package ctm.mptc.kh.ecommerce.business.persistence.repository;

import ctm.mptc.kh.ecommerce.business.persistence.entity.BusinessEntity;
import ctm.mptc.kh.ecommerce.business.persistence.entity.BusinessIdEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BusinessJpaRepository extends JpaRepository<BusinessEntity, BusinessIdEntity> {
    List<BusinessEntity> findByBusinessIdAndProductIdIn(
            UUID businessId,
            List<UUID> productIds
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BusinessEntity b WHERE b.businessId = :businessId AND b.productId = :productId")
    Optional<BusinessEntity> findByBusinessIdAndProductIdForUpdate(
            @Param("businessId") UUID businessId,
            @Param("productId") UUID productId
    );
}
