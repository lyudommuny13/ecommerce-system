package ctm.mptc.kh.ecommerce.payment.domain.port.output.message;

import ctm.mptc.kh.ecommerce.domain.event.publisher.DomainEventPublisher;
import ctm.mptc.kh.ecommerce.payment.domain.event.PaymentCompletedEvent;

public interface PaymentCompletedMessagePublisher extends DomainEventPublisher<PaymentCompletedEvent> {
}
