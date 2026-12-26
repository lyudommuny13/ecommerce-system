package ctm.mptc.kh.ecommerce.order.domain.port.output.saga;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentGatewayPort {
    void pay(UUID orderId, UUID customerId, BigDecimal price);
    void refund(UUID orderId, UUID customerId, BigDecimal amount);
}
