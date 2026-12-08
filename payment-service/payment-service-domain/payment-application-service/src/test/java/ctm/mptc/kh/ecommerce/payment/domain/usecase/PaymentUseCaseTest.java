package ctm.mptc.kh.ecommerce.payment.domain.usecase;

import ctm.mptc.kh.ecommerce.payment.domain.dto.CreatePaymentCommand;
import ctm.mptc.kh.ecommerce.payment.domain.entity.CreditEntry;
import ctm.mptc.kh.ecommerce.payment.domain.entity.CreditHistory;
import ctm.mptc.kh.ecommerce.payment.domain.entity.Payment;
import ctm.mptc.kh.ecommerce.payment.domain.event.PaymentCancelledEvent;
import ctm.mptc.kh.ecommerce.payment.domain.event.PaymentCompletedEvent;
import ctm.mptc.kh.ecommerce.payment.domain.event.PaymentFailedEvent;
import ctm.mptc.kh.ecommerce.payment.domain.mapper.PaymentDomainMapper;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.message.PaymentCancelledMessagePublisher;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.message.PaymentCompletedMessagePublisher;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.message.PaymentFailedMessagePublisher;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.repository.CreditEntryRepository;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.repository.CreditHistoryRepository;
import ctm.mptc.kh.ecommerce.payment.domain.port.output.repository.PaymentRepository;
import ctm.mptc.kh.ecommerce.payment.domain.service.PaymentDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PaymentUseCaseTest {
    @Mock PaymentDomainService domainService;
    @Mock PaymentDomainMapper mapper;
    @Mock CreditEntryRepository creditEntries;
    @Mock CreditHistoryRepository creditHistories;
    @Mock PaymentRepository payments;
    @Mock PaymentCompletedMessagePublisher completedPublisher;
    @Mock PaymentCancelledMessagePublisher cancelledPublisher;
    @Mock PaymentFailedMessagePublisher failedPublisher;
    @Mock Payment payment;
    @Mock CreditEntry creditEntry;
    @InjectMocks PaymentUseCase useCase;

    CreatePaymentCommand command;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        command = new CreatePaymentCommand(null, UUID.randomUUID(), UUID.randomUUID(), null, null);
        when(mapper.createPaymentCommandToPayment(command)).thenReturn(payment);
        when(payments.findByOrderId(command.orderId())).thenReturn(Optional.of(payment));
        when(creditEntries.findByCustomerId(isNull())).thenReturn(Optional.of(creditEntry));
        when(creditHistories.findByCustomerId(isNull())).thenReturn(Optional.of(new ArrayList<>()));
    }

    @Test
    void publishesFailedInitiation() {
        PaymentFailedEvent event = mock(PaymentFailedEvent.class);
        when(domainService.validateAndInitiatePayment(any(), any(), anyList(), anyList())).thenAnswer(invocation -> {
            invocation.<java.util.List<String>>getArgument(3).add("failed");
            return event;
        });
        useCase.completePayment(command);
        verify(failedPublisher).publish(event);
        verifyNoInteractions(completedPublisher, cancelledPublisher);
        verify(creditEntries, never()).save(any());
        verify(creditHistories, never()).save(any());
    }

    @Test
    void publishesFailedCancellation() {
        PaymentFailedEvent event = mock(PaymentFailedEvent.class);
        when(domainService.validateAndCancelPayment(any(), any(), anyList(), anyList())).thenAnswer(invocation -> {
            invocation.<java.util.List<String>>getArgument(3).add("failed");
            return event;
        });
        useCase.cancelPayment(command);
        verify(failedPublisher).publish(event);
        verifyNoInteractions(completedPublisher, cancelledPublisher);
        verify(creditEntries, never()).save(any());
        verify(creditHistories, never()).save(any());
    }

    @Test
    void publishesCompletedInitiation() {
        PaymentCompletedEvent event = mock(PaymentCompletedEvent.class);
        when(domainService.validateAndInitiatePayment(any(), any(), anyList(), anyList())).thenAnswer(invocation -> {
            invocation.<java.util.List<CreditHistory>>getArgument(2).add(mock(CreditHistory.class));
            return event;
        });
        useCase.completePayment(command);
        verify(completedPublisher).publish(event);
        verifyNoInteractions(failedPublisher, cancelledPublisher);
        verify(creditEntries).save(creditEntry);
        verify(creditHistories).save(any());
    }

    @Test
    void publishesCancelledPayment() {
        PaymentCancelledEvent event = mock(PaymentCancelledEvent.class);
        when(domainService.validateAndCancelPayment(any(), any(), anyList(), anyList())).thenAnswer(invocation -> {
            invocation.<java.util.List<CreditHistory>>getArgument(2).add(mock(CreditHistory.class));
            return event;
        });
        useCase.cancelPayment(command);
        verify(cancelledPublisher).publish(event);
        verifyNoInteractions(failedPublisher, completedPublisher);
        verify(creditEntries).save(creditEntry);
        verify(creditHistories).save(any());
    }
}