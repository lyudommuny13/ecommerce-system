package ctm.mptc.kh.ecommerce.business.domain.port.output;

import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

public interface BusinessSagaLogRepository {
    String EXECUTED = "EXECUTED";
    String COMPENSATED = "COMPENSATED";
    Optional<String> findStatus(UUID orderId, String action);
    void saveStatus(UUID orderId, String action, String status);
}
