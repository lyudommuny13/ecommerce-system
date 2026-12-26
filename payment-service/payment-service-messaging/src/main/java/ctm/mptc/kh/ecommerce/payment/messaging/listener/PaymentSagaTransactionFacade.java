package ctm.mptc.kh.ecommerce.payment.messaging.listener;

import ctm.mptc.kh.ecommerce.payment.domain.dto.CreatePaymentCommand;
import ctm.mptc.kh.ecommerce.payment.domain.usecase.PayOrderUseCase;
import ctm.mptc.kh.ecommerce.payment.domain.usecase.RefundOrderUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentSagaTransactionFacade {
    private final PayOrderUseCase payOrderUseCase;
    private final RefundOrderUseCase refundOrderUseCase;

    @Transactional
    public void pay(CreatePaymentCommand command) {
        payOrderUseCase.execute(command);
    }

    @Transactional
    public void refund(CreatePaymentCommand command) {
        refundOrderUseCase.execute(command);
    }
}
