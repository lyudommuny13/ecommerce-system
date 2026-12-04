package ctm.mptc.kh.ecommerce.notification.controller;

import ctm.mptc.kh.ecommerce.notification.dto.NotificationDto;
import ctm.mptc.kh.ecommerce.rocketmq.producer.RocketMQProducer;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.common.message.MessageConst;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final RocketMQProducer rocketMQProducer;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public NotificationDto send(@RequestBody NotificationDto notificationDto) {
        notificationDto.setKey(UUID.randomUUID().toString());
        Message<NotificationDto> message = MessageBuilder.withPayload(notificationDto)
                .setHeader(MessageConst.PROPERTY_KEYS, notificationDto.getKey())
                .setHeader(MessageConst.PROPERTY_TAGS, "created")
                .build();
        rocketMQProducer.send(
                "ecommerce_notification", "created",
                message);
        return notificationDto;
    }
}
