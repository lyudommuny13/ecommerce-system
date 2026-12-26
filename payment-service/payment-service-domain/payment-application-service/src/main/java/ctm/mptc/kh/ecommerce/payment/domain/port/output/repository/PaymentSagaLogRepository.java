package ctm.mptc.kh.ecommerce.payment.domain.port.output.repository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentSagaLogRepository {
    String EXECUTED = "EXECUTED";
    String COMPENSATED = "COMPENSATED";

    Optional<String> findStatus(UUID orderId, String action);

    void saveStatus(UUID orderId, String action, String status);
}
