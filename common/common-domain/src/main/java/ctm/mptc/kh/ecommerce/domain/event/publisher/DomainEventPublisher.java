package ctm.mptc.kh.ecommerce.domain.event.publisher;

import ctm.mptc.kh.ecommerce.domain.event.DomainEvent;

public interface DomainEventPublisher<T extends DomainEvent> {
    void publish(T domainEvent);
}
