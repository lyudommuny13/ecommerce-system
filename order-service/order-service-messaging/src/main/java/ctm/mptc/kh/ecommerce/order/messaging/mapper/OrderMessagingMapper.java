package ctm.mptc.kh.ecommerce.order.messaging.mapper;

import ctm.mptc.kh.ecommerce.order.domain.dto.CancelOrderPaymentCommand;
import ctm.mptc.kh.ecommerce.order.domain.dto.CompleteOrderPaymentCommand;
import ctm.mptc.kh.ecommerce.rocketmq.model.PaymentResponseModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMessagingMapper {
    CompleteOrderPaymentCommand paymentResponseModelToCompleteOrderPaymentCommand(PaymentResponseModel paymentResponseModel);

    CancelOrderPaymentCommand paymentResponseModelToCancelOrderPaymentCommand(PaymentResponseModel cancelOrderPaymentCommand);
}
