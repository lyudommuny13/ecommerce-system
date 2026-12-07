package ctm.mptc.kh.ecommerce.order.domain.usecase;

import ctm.mptc.kh.ecommerce.domain.valueobject.OrderId;
import ctm.mptc.kh.ecommerce.order.domain.dto.CancelOrderPaymentCommand;
import ctm.mptc.kh.ecommerce.order.domain.entity.Order;
import ctm.mptc.kh.ecommerce.order.domain.exception.OrderDomainException;
import ctm.mptc.kh.ecommerce.order.domain.port.output.repository.OrderRepository;
import ctm.mptc.kh.ecommerce.order.domain.service.OrderDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class CancelOrderPaymentUseCase {
    private final OrderRepository orderRepository;
    private final OrderDomainService orderDomainService;

    public void execute(CancelOrderPaymentCommand cancelOrderPaymentCommand) {
        log.info("Cancel order payment: {}", cancelOrderPaymentCommand);
        Order order = orderRepository.findById(new OrderId(UUID.fromString(cancelOrderPaymentCommand.orderId())))
                .orElseThrow(() -> new OrderDomainException("Order could not be found!"));
        orderDomainService.cancelOrder(order, cancelOrderPaymentCommand.failureMessages());
        orderRepository.saveOrder(order);
        log.info("Order with id: {} is cancelled", order.getId().value());
    }
}
