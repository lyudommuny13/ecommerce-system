package ctm.mptc.kh.ecommerce.order.domain.port.output.publisher;

import ctm.mptc.kh.ecommerce.domain.event.publisher.DomainEventPublisher;
import ctm.mptc.kh.ecommerce.order.domain.event.OrderCreatedEvent;

public interface OrderCreatedMessagePublisher extends DomainEventPublisher<OrderCreatedEvent> {

}
