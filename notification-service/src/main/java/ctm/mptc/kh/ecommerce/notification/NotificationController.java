package ctm.mptc.kh.ecommerce.notification;

import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final RocketMQTemplate rocketMQTemplate;

    @PostMapping
    public SendResult send(@RequestBody NotificationRequest notificationRequest) {
        return rocketMQTemplate.syncSend("notification-topic", notificationRequest);
    }
}
