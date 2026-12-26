package ctm.mptc.kh.ecommerce.order.messaging.saga;

import ctm.mptc.kh.ecommerce.order.domain.port.output.saga.PaymentGatewayPort;
import ctm.mptc.kh.ecommerce.saga.PaymentSagaCommand;
import ctm.mptc.kh.ecommerce.saga.SagaReply;
import ctm.mptc.kh.ecommerce.saga.SagaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class RocketMQPaymentGatewayAdapter implements PaymentGatewayPort {

    private static final long TIMEOUT_MS = 5000L;
    private final RocketMQTemplate rocketMQTemplate;

    @Override
    public void pay(UUID orderId, UUID customerId, BigDecimal price) {
        PaymentSagaCommand cmd = new PaymentSagaCommand(orderId, customerId, price);
        // ── sends to payment-service and WAITS for its reply (Hop 4 → Hop 5)
        SagaReply reply = rocketMQTemplate.sendAndReceive(
                SagaTopics.PAYMENT_PAY, cmd, SagaReply.class, TIMEOUT_MS);
        if (reply == null || !reply.success()) {
            throw new IllegalStateException(
                    reply != null ? reply.message() : "payment-service pay timed out");
        }
    }

    @Override
    public void refund(UUID orderId, UUID customerId, BigDecimal amount) {
        PaymentSagaCommand cmd = new PaymentSagaCommand(orderId, customerId, amount);
        SagaReply reply = rocketMQTemplate.sendAndReceive(SagaTopics.PAYMENT_REFUND, cmd, SagaReply.class, TIMEOUT_MS);
        if (reply == null || !reply.success()) {
            throw new IllegalStateException(reply != null ? reply.message() : "payment-service pay time out");
        }
    }
}
