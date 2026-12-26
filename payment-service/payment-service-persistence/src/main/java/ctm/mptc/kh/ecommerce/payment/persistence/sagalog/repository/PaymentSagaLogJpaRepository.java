package ctm.mptc.kh.ecommerce.payment.persistence.sagalog.repository;

import ctm.mptc.kh.ecommerce.payment.persistence.sagalog.entity.PaymentSagaLogEntity;
import ctm.mptc.kh.ecommerce.payment.persistence.sagalog.entity.PaymentSagaLogIdEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentSagaLogJpaRepository extends JpaRepository<PaymentSagaLogEntity, PaymentSagaLogIdEntity> {
}
