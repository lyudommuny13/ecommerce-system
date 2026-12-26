package ctm.mptc.kh.ecommerce.payment.persistence.sagalog.adapter;

import ctm.mptc.kh.ecommerce.payment.domain.port.output.repository.PaymentSagaLogRepository;
import ctm.mptc.kh.ecommerce.payment.persistence.sagalog.entity.PaymentSagaLogEntity;
import ctm.mptc.kh.ecommerce.payment.persistence.sagalog.entity.PaymentSagaLogIdEntity;
import ctm.mptc.kh.ecommerce.payment.persistence.sagalog.repository.PaymentSagaLogJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PaymentSagaLogRepositoryImpl implements PaymentSagaLogRepository {
    private final PaymentSagaLogJpaRepository paymentSagaLogJpaRepository;

    @Override
    public Optional<String> findStatus(UUID orderId, String action) {
        return paymentSagaLogJpaRepository.findById(new PaymentSagaLogIdEntity(orderId, action))
                .map(PaymentSagaLogEntity::getStatus);
    }

    @Override
    public void saveStatus(UUID orderId, String action, String status) {
        PaymentSagaLogEntity paymentSagaLogEntity = new PaymentSagaLogEntity();
        paymentSagaLogEntity.setOrderId(orderId);
        paymentSagaLogEntity.setAction(action);
        paymentSagaLogEntity.setStatus(status);
        paymentSagaLogEntity.setUpdatedAt(Instant.now());
        paymentSagaLogJpaRepository.save(paymentSagaLogEntity);
    }
}
