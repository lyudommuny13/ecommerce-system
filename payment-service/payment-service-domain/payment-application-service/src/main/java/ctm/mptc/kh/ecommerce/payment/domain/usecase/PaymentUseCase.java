package ctm.mptc.kh.ecommerce.payment.domain.usecase;

import ctm.mptc.kh.ecommerce.payment.domain.dto.CreatePaymentCommand;
import ctm.mptc.kh.ecommerce.payment.domain.entity.CreditEntry;
import ctm.mptc.kh.ecommerce.payment.domain.entity.CreditHistory;
import ctm.mptc.kh.ecommerce.payment.domain.entity.Payment;
import ctm.mptc.kh.ecommerce.payment.domain.event.PaymentCancelledEvent;
import ctm.mptc.kh.ecommerce.payment.domain.event.PaymentCompletedEvent;
import ctm.mptc.kh.ecommerce.payment.domain.event.PaymentEvent;
import ctm.mptc.kh.ecommerce.payment.domain.event.PaymentFailedEvent;
import ctm.mptc.kh.ecommerce.payment.domain.exception.PaymentDomainException;
import ctm.mptc.kh.ecommerce.payment.domain.mapper.PaymentDomainMapper;
import ctm.mptc.kh.ecommerce.payment.domain.port.input.message.PaymentRequestMessageListener;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.message.PaymentCancelledMessagePublisher;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.message.PaymentCompletedMessagePublisher;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.message.PaymentFailedMessagePublisher;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.repository.CreditEntryRepository;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.repository.CreditHistoryRepository;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.repository.PaymentRepository;
import ctm.mptc.kh.ecommerce.payment.domain.service.PaymentDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentUseCase implements PaymentRequestMessageListener {

    private final PaymentDomainService paymentDomainService;
    private final PaymentDomainMapper paymentDomainMapper;
    private final CreditEntryRepository creditEntryRepository;
    private final CreditHistoryRepository creditHistoryRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentCompletedMessagePublisher paymentCompletedMessagePublisher;
    private final PaymentCancelledMessagePublisher paymentCancelledMessagePublisher;
    private final PaymentFailedMessagePublisher paymentFailedMessagePublisher;

    @Override
    public void completePayment(CreatePaymentCommand createPaymentCommand) {
        log.info("Start completePayment use case with orderId: {}", createPaymentCommand.orderId());

        Payment payment = paymentDomainMapper.createPaymentCommandToPayment(createPaymentCommand);

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit entry not found for customer"));

        List<CreditHistory> creditHistories = creditHistoryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit history not found for customer"));

        creditHistories.forEach(creditHistory -> log.info("Credit {} history: {}",
                creditHistory.getTransactionType(),
                creditHistory.getAmount().getAmount()));

        List<String> failureMessages = new ArrayList<>();
        PaymentEvent paymentEvent = paymentDomainService.validateAndInitiatePayment(payment, creditEntry,
                creditHistories, failureMessages);
        log.info("Payment event: {}", paymentEvent);

        // start saving into database
        paymentRepository.save(payment);
        if (failureMessages.isEmpty()) {
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(creditHistories.getLast());
        }

        // start publishing event into message broker
        if (paymentEvent instanceof PaymentCompletedEvent completedEvent) {
            paymentCompletedMessagePublisher.publish(completedEvent);
        } else if (paymentEvent instanceof PaymentFailedEvent failedEvent) {
            paymentFailedMessagePublisher.publish(failedEvent);
        } else {
            throw new PaymentDomainException("Unexpected payment initiation event: " + paymentEvent);
        }
    }

    @Override
    public void cancelPayment(CreatePaymentCommand cancelPaymentCommand) {
        log.info("Start cancelPayment use case with orderId: {}", cancelPaymentCommand.orderId());

        Payment payment = paymentRepository.findByOrderId(cancelPaymentCommand.orderId())
                .orElseThrow(() -> new PaymentDomainException("Payment not found for orderId: " + cancelPaymentCommand.orderId()));

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit entry not found for customer"));

        List<CreditHistory> creditHistories = creditHistoryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit history not found for customer"));

        List<String> failureMessages = new ArrayList<>();

        PaymentEvent paymentEvent = paymentDomainService.validateAndCancelPayment(payment, creditEntry, creditHistories, failureMessages);
        log.info("Payment event: {}", paymentEvent);

        // start saving into database
        paymentRepository.save(payment);
        if (failureMessages.isEmpty()) {
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(creditHistories.getLast());
        }

        // start publishing event into message broker
        if (paymentEvent instanceof PaymentCancelledEvent cancelledEvent) {
            paymentCancelledMessagePublisher.publish(cancelledEvent);
        } else if (paymentEvent instanceof PaymentFailedEvent failedEvent) {
            paymentFailedMessagePublisher.publish(failedEvent);
        } else {
            throw new PaymentDomainException("Unexpected payment cancellation event: " + paymentEvent);
        }
    }
}
