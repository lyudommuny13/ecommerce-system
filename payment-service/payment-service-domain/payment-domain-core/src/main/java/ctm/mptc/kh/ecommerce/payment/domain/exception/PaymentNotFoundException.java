package ctm.mptc.kh.ecommerce.payment.domain.exception;

import ctm.mptc.kh.ecommerce.domain.exception.DomainException;

public class PaymentNotFoundException extends DomainException {
    public PaymentNotFoundException(String message) {
        super(message);
    }

    public PaymentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
