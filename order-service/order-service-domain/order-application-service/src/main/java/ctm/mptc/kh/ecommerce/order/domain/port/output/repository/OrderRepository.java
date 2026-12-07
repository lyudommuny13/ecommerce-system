package ctm.mptc.kh.ecommerce.order.domain.port.output.repository;

import ctm.mptc.kh.ecommerce.domain.valueobject.OrderId;
import ctm.mptc.kh.ecommerce.order.domain.entity.Order;

import java.util.Optional;

public interface OrderRepository {

    Order saveOrder(Order order);

    Optional<Order> findById(OrderId orderId);
}
