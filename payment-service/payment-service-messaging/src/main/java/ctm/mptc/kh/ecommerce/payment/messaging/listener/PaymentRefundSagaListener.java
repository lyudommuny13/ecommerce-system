package ctm.mptc.kh.ecommerce.payment.messaging.listener;

import ctm.mptc.kh.ecommerce.domain.valueobject.PaymentOrderStatus;
import ctm.mptc.kh.ecommerce.payment.domain.dto.CreatePaymentCommand;
import ctm.mptc.kh.ecommerce.saga.PaymentSagaCommand;
import ctm.mptc.kh.ecommerce.saga.SagaReply;
import ctm.mptc.kh.ecommerce.saga.SagaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQReplyListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        topic = SagaTopics.PAYMENT_REFUND,
        consumerGroup = "${spring.application.name}-refund-group"
)
public class PaymentRefundSagaListener implements RocketMQReplyListener<PaymentSagaCommand, SagaReply> {
    private final PaymentSagaTransactionFacade facade;

    @Override
    public SagaReply onMessage(PaymentSagaCommand msg) {
        log.info("Refund received for orderId={} customerId={} price={}",
                msg.orderId(), msg.customerId(), msg.price());
        try {
            facade.refund(new CreatePaymentCommand(
                    null, msg.orderId(), msg.customerId(), msg.price(), PaymentOrderStatus.CANCELLED));
            return SagaReply.ok(msg.orderId());
        } catch (Exception ex) {
            log.error("Refund failed for orderId={}: {}", msg.orderId(), ex.getMessage(), ex);
            return SagaReply.fail(msg.orderId(), "PAYMENT_REFUND_FAILED", ex.getMessage());
        }
    }
}
