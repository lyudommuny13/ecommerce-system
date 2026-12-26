package ctm.mptc.kh.ecommerce.order.messaging.saga;

import ctm.mptc.kh.ecommerce.domain.valueobject.PaymentStatus;
import ctm.mptc.kh.ecommerce.order.domain.dto.CompleteOrderPaymentCommand;
import ctm.mptc.kh.ecommerce.order.domain.dto.CreateOrderCommand;
import ctm.mptc.kh.ecommerce.order.domain.dto.CreateOrderResult;
import ctm.mptc.kh.ecommerce.order.domain.port.input.CreateOrderInputPort;
import ctm.mptc.kh.ecommerce.order.domain.usecase.CompleteOrderPaymentUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.seata.spring.annotation.GlobalTransactional;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class CreateOrderAdapter implements CreateOrderInputPort {

    private final OrderSagaStep orderSagaStep;
    private final StockSagaStep stockSagaStep;
    private final PaymentSagaStep paymentSagaStep;
    private final CompleteOrderPaymentUseCase completeOrderPaymentUseCase;

    @GlobalTransactional(name = "order-saga-tx", rollbackFor = Exception.class)
    @Override
    public CreateOrderResult execute(CreateOrderCommand command) {
        // 1. Create order
        CreateOrderResult createOrderResult = orderSagaStep.createOrder(null, command);
        String orderId = createOrderResult.orderId().toString();

        // 2. Reduce stock
        stockSagaStep.reduceStock(null, orderId, command.businessId().toString(), command.items());

        // 3. Pay
        paymentSagaStep.pay(null, orderId, command.businessId().toString(), command.price());

        // 4. Confirm order
        completeOrderPaymentUseCase.execute(CompleteOrderPaymentCommand.builder()
                .orderId(orderId)
                .customerId(command.customerId().toString())
                .price(command.price())
                .paymentStatus(PaymentStatus.COMPLETED)
                .createdAt(Instant.now())
                .failureMessages(List.of())
                .build());

        log.info("Order Saga completed successfully for orderId={}", orderId);

        return createOrderResult;
    }
}
