package ctm.mptc.kh.ecommerce.payment.domain.usecase;

import ctm.mptc.kh.ecommerce.payment.domain.dto.CreatePaymentCommand;
import ctm.mptc.kh.ecommerce.payment.domain.entity.CreditEntry;
import ctm.mptc.kh.ecommerce.payment.domain.entity.CreditHistory;
import ctm.mptc.kh.ecommerce.payment.domain.entity.Payment;
import ctm.mptc.kh.ecommerce.payment.domain.exception.PaymentDomainException;
import ctm.mptc.kh.ecommerce.payment.domain.mapper.PaymentDomainMapper;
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
public class PayOrderUseCase {
    public static final String ACTION = "PAY";

    private final PaymentDomainService paymentDomainService;
    private final PaymentDomainMapper paymentDomainMapper;
    private final CreditEntryRepository creditEntryRepository;
    private final CreditHistoryRepository creditHistoryRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentSagaLogRepository sagaLogRepository;

    public void execute(CreatePaymentCommand command) {
        Optional<String> status = sagaLogRepository.findStatus(command.orderId(), ACTION);
        if (status.isPresent()) {
            if (PaymentSagaLogRepository.EXECUTED.equals(status.get())) {
                log.info("Idempotent replay ignored for Pay orderId={}", command.orderId());
                return;
            }
            if (PaymentSagaLogRepository.COMPENSATED.equals(status.get())) {
                throw new PaymentDomainException(
                        "Anti-suspension: payment already compensated for orderId=" + command.orderId());
            }
        }

        Payment payment = paymentDomainMapper.createPaymentCommandToPayment(command);

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException(
                        "Credit entry not found for customer " + command.customerId()));

        List<CreditHistory> creditHistories = creditHistoryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException(
                        "Credit history not found for customer " + command.customerId()));

        List<String> failureMessages = new ArrayList<>();
        paymentDomainService.validateAndInitiatePayment(payment, creditEntry, creditHistories, failureMessages);
        if (!failureMessages.isEmpty()) {
            throw new PaymentDomainException(String.join("; ", failureMessages));
        }

        paymentRepository.save(payment);
        creditEntryRepository.save(creditEntry);
        creditHistoryRepository.save(creditHistories.getLast());

        sagaLogRepository.saveStatus(command.orderId(), ACTION, PaymentSagaLogRepository.EXECUTED);
        log.info("Paid order successfully orderId={}", command.orderId());
    }
}
