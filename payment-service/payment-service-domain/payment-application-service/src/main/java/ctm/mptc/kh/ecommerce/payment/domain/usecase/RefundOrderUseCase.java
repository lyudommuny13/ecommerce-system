package ctm.mptc.kh.ecommerce.payment.domain.usecase;

import ctm.mptc.kh.ecommerce.payment.domain.dto.CreatePaymentCommand;
import ctm.mptc.kh.ecommerce.payment.domain.entity.CreditEntry;
import ctm.mptc.kh.ecommerce.payment.domain.entity.CreditHistory;
import ctm.mptc.kh.ecommerce.payment.domain.entity.Payment;
import ctm.mptc.kh.ecommerce.payment.domain.exception.PaymentDomainException;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.repository.CreditEntryRepository;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.repository.CreditHistoryRepository;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.repository.PaymentRepository;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.repository.PaymentSagaLogRepository;
import ctm.mptc.kh.ecommerce.payment.domain.service.PaymentDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class RefundOrderUseCase {
    private final PaymentDomainService paymentDomainService;
    private final CreditEntryRepository creditEntryRepository;
    private final CreditHistoryRepository creditHistoryRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentSagaLogRepository sagaLogRepository;

    public void execute(CreatePaymentCommand command) {
        Optional<String> status = sagaLogRepository.findStatus(command.orderId(), PayOrderUseCase.ACTION);
        if (status.isEmpty()) {
            // Empty compensation: pay never happened (or not yet). Record it so a late pay is rejected.
            sagaLogRepository.saveStatus(
                    command.orderId(), PayOrderUseCase.ACTION, PaymentSagaLogRepository.COMPENSATED);
            log.warn("Empty compensation recorded for Refund orderId={}", command.orderId());
            return;
        }
        if (PaymentSagaLogRepository.COMPENSATED.equals(status.get())) {
            log.info("Idempotent compensation replay ignored for Refund orderId={}", command.orderId());
            return;
        }

        Payment payment = paymentRepository.findByOrderId(command.orderId())
                .orElseThrow(() -> new PaymentDomainException(
                        "Payment not found for orderId: " + command.orderId()));

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit entry not found for customer"));

        List<CreditHistory> creditHistories = creditHistoryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit history not found for customer"));

        List<String> failureMessages = new ArrayList<>();
        paymentDomainService.validateAndCancelPayment(payment, creditEntry, creditHistories, failureMessages);
        if (!failureMessages.isEmpty()) {
            throw new PaymentDomainException(String.join("; ", failureMessages));
        }

        paymentRepository.save(payment);
        creditEntryRepository.save(creditEntry);
        creditHistoryRepository.save(creditHistories.getLast());

        sagaLogRepository.saveStatus(
                command.orderId(), PayOrderUseCase.ACTION, PaymentSagaLogRepository.COMPENSATED);
        log.info("Refunded order successfully orderId={}", command.orderId());
    }
}
