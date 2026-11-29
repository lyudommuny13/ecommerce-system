//package ctm.mptc.kh.ecommerce.notification;
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.kafka.core.KafkaTemplate;
//import org.springframework.stereotype.Component;
//
//@Component
//@RequiredArgsConstructor
//public class OrderEventConsumer {
//
//    private final KafkaTemplate<String, String> kafkaTemplate;
//
//    @KafkaListener(topics = "order-created-event-topic", groupId = "${spring.application.name}")
//    public void listen(String payload) {
//        IO.print("Order event received: ");
//        IO.print(payload);
//        kafkaTemplate.send("test-topic", payload);
//    }
//}
