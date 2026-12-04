package ctm.mptc.kh.ecommerce.payment.domain.port.output.repository;

import ctm.mptc.kh.ecommerce.payment.domain.entity.Payment;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {
    Payment savePayment(Payment payment);

    Optional<Payment> findByOrderId(UUID orderId);
}
