package ctm.mptc.kh.ecommerce.payment.domain.port.input.message;

import ctm.mptc.kh.ecommerce.payment.domain.dto.CreatePaymentCommand;

public interface PaymentRequestMessageListener {
    void completePayment(CreatePaymentCommand createPaymentCommand);

    void cancelPayment(CreatePaymentCommand cancelPaymentCommand);
}
