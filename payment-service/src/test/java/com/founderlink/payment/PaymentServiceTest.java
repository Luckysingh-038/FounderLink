package com.founderlink.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.founderlink.payment.dto.PaymentRequest;
import com.founderlink.payment.dto.PaymentResponse;
import com.founderlink.payment.entity.Payment;
import com.founderlink.payment.event.EventPublisher;
import com.founderlink.payment.exception.InvalidInputException;
import com.founderlink.payment.exception.ResourceNotFoundException;
import com.founderlink.payment.repository.PaymentRepository;
import com.founderlink.payment.service.PaymentService;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private PaymentService paymentService;

    private PaymentRequest request;
    private Payment payment;

    @BeforeEach
    public void setUp() {

        // Setup request
        request = new PaymentRequest();
        request.setInvestmentId(1L);
        request.setSenderId(2L);
        request.setReceiverId(1L);
        request.setAmount(50000.0);
        request.setPaymentMethod("BANK_TRANSFER");

        // Setup payment entity
        payment = new Payment();
        payment.setId(1L);
        payment.setInvestmentId(1L);
        payment.setSenderId(2L);
        payment.setReceiverId(1L);
        payment.setAmount(50000.0);
        payment.setStatus("PENDING");
        payment.setPaymentMethod("BANK_TRANSFER");
        payment.setCreatedAt(LocalDateTime.now());
    }

    // ─── MAKE PAYMENT TESTS ───

    @Test
    public void testMakePayment_Success() {
        when(paymentRepository.save(any(Payment.class)))
            .thenReturn(payment);

        PaymentResponse response =
            paymentService.makePayment(request);

        assertNotNull(response);
        assertEquals(1L, response.getInvestmentId());
        assertEquals(2L, response.getSenderId());
        assertEquals(1L, response.getReceiverId());
        assertEquals(50000.0, response.getAmount());
        assertEquals("PENDING", response.getStatus());
        verify(paymentRepository, times(1))
            .save(any(Payment.class));
    }

    @Test
    public void testMakePayment_NullInvestmentId() {
        request.setInvestmentId(null);

        assertThrows(InvalidInputException.class, () -> {
            paymentService.makePayment(request);
        });
    }

    @Test
    public void testMakePayment_NullSenderId() {
        request.setSenderId(null);

        assertThrows(InvalidInputException.class, () -> {
            paymentService.makePayment(request);
        });
    }

    @Test
    public void testMakePayment_NullReceiverId() {
        request.setReceiverId(null);

        assertThrows(InvalidInputException.class, () -> {
            paymentService.makePayment(request);
        });
    }

    @Test
    public void testMakePayment_InvalidAmount() {
        request.setAmount(-100.0);

        assertThrows(InvalidInputException.class, () -> {
            paymentService.makePayment(request);
        });
    }

    @Test
    public void testMakePayment_EmptyPaymentMethod() {
        request.setPaymentMethod("");

        assertThrows(InvalidInputException.class, () -> {
            paymentService.makePayment(request);
        });
    }

    @Test
    public void testMakePayment_SameSenderReceiver() {
        request.setReceiverId(2L);

        assertThrows(InvalidInputException.class, () -> {
            paymentService.makePayment(request);
        });
    }

    // ─── GET PAYMENT TESTS ───

    @Test
    public void testGetPaymentById_Success() {
        when(paymentRepository.findById(anyLong()))
            .thenReturn(Optional.of(payment));

        PaymentResponse response =
            paymentService.getPaymentById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(50000.0, response.getAmount());
    }

    @Test
    public void testGetPaymentById_NotFound() {
        when(paymentRepository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            paymentService.getPaymentById(999L);
        });
    }

    @Test
    public void testGetAllPayments_Success() {
        when(paymentRepository.findAll())
            .thenReturn(Arrays.asList(payment));

        List<PaymentResponse> responses =
            paymentService.getAllPayments();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals("PENDING", responses.get(0).getStatus());
    }

    @Test
    public void testGetPaymentsBySender_Success() {
        when(paymentRepository.findBySenderId(anyLong()))
            .thenReturn(Arrays.asList(payment));

        List<PaymentResponse> responses =
            paymentService.getPaymentsBySender(2L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(2L, responses.get(0).getSenderId());
    }

    @Test
    public void testGetPaymentsByReceiver_Success() {
        when(paymentRepository.findByReceiverId(anyLong()))
            .thenReturn(Arrays.asList(payment));

        List<PaymentResponse> responses =
            paymentService.getPaymentsByReceiver(1L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).getReceiverId());
    }

    // ─── MARK SUCCESS/FAILED TESTS ───

    @Test
    public void testMarkSuccess_Success() {
        Payment successPayment = new Payment();
        successPayment.setId(1L);
        successPayment.setInvestmentId(1L);
        successPayment.setSenderId(2L);
        successPayment.setReceiverId(1L);
        successPayment.setAmount(50000.0);
        successPayment.setStatus("SUCCESS");
        successPayment.setPaymentMethod("BANK_TRANSFER");
        successPayment.setCreatedAt(LocalDateTime.now());

        when(paymentRepository.findById(anyLong()))
            .thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class)))
            .thenReturn(successPayment);

        PaymentResponse response =
            paymentService.markSuccess(1L);

        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());
        verify(paymentRepository, times(1))
            .save(any(Payment.class));
    }

    @Test
    public void testMarkSuccess_NotFound() {
        when(paymentRepository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            paymentService.markSuccess(999L);
        });
    }

    @Test
    public void testMarkFailed_Success() {
        Payment failedPayment = new Payment();
        failedPayment.setId(1L);
        failedPayment.setInvestmentId(1L);
        failedPayment.setSenderId(2L);
        failedPayment.setReceiverId(1L);
        failedPayment.setAmount(50000.0);
        failedPayment.setStatus("FAILED");
        failedPayment.setPaymentMethod("BANK_TRANSFER");
        failedPayment.setCreatedAt(LocalDateTime.now());

        when(paymentRepository.findById(anyLong()))
            .thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class)))
            .thenReturn(failedPayment);

        PaymentResponse response =
            paymentService.markFailed(1L);

        assertNotNull(response);
        assertEquals("FAILED", response.getStatus());
    }

    @Test
    public void testMarkFailed_NotFound() {
        when(paymentRepository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            paymentService.markFailed(999L);
        });
    }
}