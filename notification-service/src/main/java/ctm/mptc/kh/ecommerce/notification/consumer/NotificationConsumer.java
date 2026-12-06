package ctm.mptc.kh.ecommerce.notification.consumer;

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
public class NotificationConsumer extends RocketMQConsumer<PaymentRequestModel> {

    protected NotificationConsumer(JsonMapper jsonMapper) {
        super(jsonMapper);
    }

    @Override
    protected void handle(Message<PaymentRequestModel> message) {
        log.info("Notification received: {}", message.getPayload().orderId());
    }
}
