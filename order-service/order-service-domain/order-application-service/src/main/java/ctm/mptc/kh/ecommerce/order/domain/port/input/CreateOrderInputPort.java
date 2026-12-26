package ctm.mptc.kh.ecommerce.order.domain.port.input;

import ctm.mptc.kh.ecommerce.order.domain.dto.CreateOrderCommand;
import ctm.mptc.kh.ecommerce.order.domain.dto.CreateOrderResult;

public interface CreateOrderInputPort {
    CreateOrderResult execute(CreateOrderCommand createOrderCommand);
}
