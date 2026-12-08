package ctm.mptc.kh.ecommerce.order.domain.entity;

import ctm.mptc.kh.ecommerce.domain.valueobject.OrderStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderTest {
    @Test
    void cancelsPendingOrderWithImmutableExistingMessages() {
        Order order = Order.builder().orderStatus(OrderStatus.PENDING)
                .failureMessages(List.of("existing")).build();

        order.cancel(List.of("insufficient credit", "insufficient credit history"));

        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
        assertEquals(List.of("existing", "insufficient credit", "insufficient credit history"), order.getFailureMessages());
    }

    @Test
    void appendsMessagesAcrossCancellationStages() {
        Order order = Order.builder().orderStatus(OrderStatus.PAID).build();

        order.initCancel(List.of("first"));
        order.cancel(List.of("second", " "));

        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
        assertEquals(List.of("first", "second"), order.getFailureMessages());
    }
}