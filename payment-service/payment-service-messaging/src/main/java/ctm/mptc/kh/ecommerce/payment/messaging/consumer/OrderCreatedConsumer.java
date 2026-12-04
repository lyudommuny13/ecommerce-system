package ctm.mptc.kh.ecommerce.payment.messaging.consumer;

import ctm.mptc.kh.ecommerce.rocketmq.consumer.RocketMQConsumer;
import ctm.mptc.kh.ecommerce.rocketmq.model.PaymentRequestModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = "ecommerce_order",
        consumerGroup = "${spring.application.name}"
)
public class OrderCreatedConsumer extends RocketMQConsumer<PaymentRequestModel> {

    protected OrderCreatedConsumer(JsonMapper jsonMapper) {
        super(jsonMapper);
    }

    @Override
    protected void handle(Message<PaymentRequestModel> message) {
        log.info("Payment received orderEvent: {} = {}",
                message.getPayload().orderId(),
                message.getPayload().customerId()
        );
    }
}
