package ctm.mptc.kh.ecommerce.order.messaging.saga;

import ctm.mptc.kh.ecommerce.order.domain.port.output.saga.PaymentGatewayPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.seata.rm.tcc.api.BusinessActionContext;
import org.apache.seata.rm.tcc.api.BusinessActionContextParameter;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentSagaStepImpl implements PaymentSagaStep{

    private final PaymentGatewayPort paymentGatewayPort;

    @Override
    public boolean pay(BusinessActionContext context,
                       @BusinessActionContextParameter(paramName = "orderId") String orderId,
                       @BusinessActionContextParameter(paramName = "customerId") String customerId,
                       @BusinessActionContextParameter(paramName = "price") BigDecimal price) {
        paymentGatewayPort.pay(UUID.fromString(orderId), UUID.fromString(customerId), price);
        return true;
    }

    @Override
    public boolean refund(BusinessActionContext context) {
        String orderId = String.valueOf(context.getActionContext("orderId"));
        String customerId = String.valueOf(context.getActionContext("customerId"));
        BigDecimal price = new BigDecimal(String.valueOf(context.getActionContext("price")));
        log.info("Saga Compensation [Refund]: orderId={} customerId={} price={}", orderId, customerId, price);
        paymentGatewayPort.refund(UUID.fromString(orderId), UUID.fromString(customerId), price);
        return true;
    }
}
