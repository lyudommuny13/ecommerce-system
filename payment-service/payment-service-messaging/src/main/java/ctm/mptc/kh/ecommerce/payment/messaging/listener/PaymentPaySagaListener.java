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
        topic = SagaTopics.PAYMENT_PAY,
        consumerGroup = "${spring.application.name}-pay-group"
)
public class PaymentPaySagaListener implements RocketMQReplyListener<PaymentSagaCommand, SagaReply> {

    private final PaymentSagaTransactionFacade facade;

    @Override
    public SagaReply onMessage(PaymentSagaCommand msg) {
        log.info("Pay received for orderId={} customerId={} price={}",
                msg.orderId(), msg.customerId(), msg.price());
        try {
            facade.pay(new CreatePaymentCommand(
                    null, msg.orderId(), msg.customerId(), msg.price(), PaymentOrderStatus.PENDING));
            return SagaReply.ok(msg.orderId());
        } catch (Exception ex) {
            log.error("Pay failed for orderId={}: {}", msg.orderId(), ex.getMessage(), ex);
            return SagaReply.fail(msg.orderId(), "PAYMENT_PAY_FAILED", ex.getMessage());
        }
    }
}