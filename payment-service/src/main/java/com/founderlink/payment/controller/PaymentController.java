//package com.founderlink.payment.controller;
//
//import com.founderlink.payment.dto.PaymentRequest;
//import com.founderlink.payment.dto.PaymentResponse;
//import com.founderlink.payment.service.PaymentService;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/payments")
//public class PaymentController {
//
//    // Logger
//    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
//
//    @Autowired
//    private PaymentService paymentService;
//
//    // Make payment
//    @PostMapping
//    public ResponseEntity<PaymentResponse> makePayment(
//            @RequestBody PaymentRequest request) {
//        logger.info("POST /payments - makePayment called");
//        return ResponseEntity.ok(paymentService.makePayment(request));
//    }
//
//    // Get payment by ID
//    @GetMapping("/{id}")
//    public ResponseEntity<PaymentResponse> getPaymentById(
//            @PathVariable Long id) {
//        logger.info("GET /payments/{} - getPaymentById called", id);
//        return ResponseEntity.ok(paymentService.getPaymentById(id));
//    }
//
//    // Get all payments
//    @GetMapping
//    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
//        logger.info("GET /payments - getAllPayments called");
//        return ResponseEntity.ok(paymentService.getAllPayments());
//    }
//
//    // Get payments by sender
//    @GetMapping("/sender/{senderId}")
//    public ResponseEntity<List<PaymentResponse>> getPaymentsBySender(
//            @PathVariable Long senderId) {
//        logger.info("GET /payments/sender/{} called", senderId);
//        return ResponseEntity.ok(paymentService.getPaymentsBySender(senderId));
//    }
//
//    // Get payments by receiver
//    @GetMapping("/receiver/{receiverId}")
//    public ResponseEntity<List<PaymentResponse>> getPaymentsByReceiver(
//            @PathVariable Long receiverId) {
//        logger.info("GET /payments/receiver/{} called", receiverId);
//        return ResponseEntity.ok(paymentService.getPaymentsByReceiver(receiverId));
//    }
//
//    // Get payments by investment
//    @GetMapping("/investment/{investmentId}")
//    public ResponseEntity<List<PaymentResponse>> getPaymentsByInvestment(
//            @PathVariable Long investmentId) {
//        logger.info("GET /payments/investment/{} called", investmentId);
//        return ResponseEntity.ok(paymentService.getPaymentsByInvestment(investmentId));
//    }
//
//    // Mark payment as SUCCESS
//    @PutMapping("/{id}/success")
//    public ResponseEntity<PaymentResponse> markSuccess(
//            @PathVariable Long id) {
//        logger.info("PUT /payments/{}/success called", id);
//        return ResponseEntity.ok(paymentService.markSuccess(id));
//    }
//
//    // Mark payment as FAILED
//    @PutMapping("/{id}/failed")
//    public ResponseEntity<PaymentResponse> markFailed(
//            @PathVariable Long id) {
//        logger.info("PUT /payments/{}/failed called", id);
//        return ResponseEntity.ok(paymentService.markFailed(id));
//    }
//}


package com.founderlink.payment.controller;

import com.founderlink.payment.dto.PaymentRequest;
import com.founderlink.payment.dto.PaymentResponse;
import com.founderlink.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/payments")
@Tag(name = "Payment",
    description = "APIs for processing payments")
@SecurityRequirement(name = "Bearer Authentication")
public class PaymentController {

    private static final Logger logger =
        LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private PaymentService paymentService;

    @Operation(
        summary = "Make payment",
        description = "Process new payment for investment. " +
            "Payment methods: BANK_TRANSFER, UPI, CARD. " +
            "Status auto-set to PENDING."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Payment processed"),
        @ApiResponse(responseCode = "400",
            description = "❌ Invalid input")
    })
    @PostMapping
    public ResponseEntity<PaymentResponse> makePayment(
            @Parameter(description = "Payment details",
                required = true)
            @RequestBody PaymentRequest request) {
        logger.info("POST /payments called");
        return ResponseEntity.ok(paymentService.makePayment(request));
    }

    @Operation(
        summary = "Get payment by ID",
        description = "Get specific payment by ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Payment found"),
        @ApiResponse(responseCode = "404",
            description = "❌ Payment not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @Parameter(description = "Payment ID", required = true)
            @PathVariable Long id) {
        logger.info("GET /payments/{} called", id);
        return ResponseEntity.ok(paymentService.getPaymentById(id));
    }

    @Operation(
        summary = "Get all payments",
        description = "Get all payments — cached"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of payments")
    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        logger.info("GET /payments called");
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @Operation(
        summary = "Get by sender",
        description = "Get all payments made by sender"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of payments")
    @GetMapping("/sender/{senderId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsBySender(
            @Parameter(description = "Sender ID", required = true)
            @PathVariable Long senderId) {
        return ResponseEntity.ok(
            paymentService.getPaymentsBySender(senderId));
    }

    @Operation(
        summary = "Get by receiver",
        description = "Get all payments received"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of payments")
    @GetMapping("/receiver/{receiverId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByReceiver(
            @Parameter(description = "Receiver ID", required = true)
            @PathVariable Long receiverId) {
        return ResponseEntity.ok(
            paymentService.getPaymentsByReceiver(receiverId));
    }

    @Operation(
        summary = "Get by investment",
        description = "Get all payments for an investment"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of payments")
    @GetMapping("/investment/{investmentId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByInvestment(
            @Parameter(description = "Investment ID", required = true)
            @PathVariable Long investmentId) {
        return ResponseEntity.ok(
            paymentService.getPaymentsByInvestment(investmentId));
    }

    @Operation(
        summary = "Mark as SUCCESS",
        description = "Mark payment successful. " +
            "Triggers PAYMENT_SUCCESS RabbitMQ event."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Payment marked SUCCESS"),
        @ApiResponse(responseCode = "404",
            description = "❌ Payment not found")
    })
    @PutMapping("/{id}/success")
    public ResponseEntity<PaymentResponse> markSuccess(
            @Parameter(description = "Payment ID", required = true)
            @PathVariable Long id) {
        logger.info("PUT /payments/{}/success called", id);
        return ResponseEntity.ok(paymentService.markSuccess(id));
    }

    @Operation(
        summary = "Mark as FAILED",
        description = "Mark payment as failed"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Payment marked FAILED"),
        @ApiResponse(responseCode = "404",
            description = "❌ Payment not found")
    })
    @PutMapping("/{id}/failed")
    public ResponseEntity<PaymentResponse> markFailed(
            @Parameter(description = "Payment ID", required = true)
            @PathVariable Long id) {
        logger.info("PUT /payments/{}/failed called", id);
        return ResponseEntity.ok(paymentService.markFailed(id));
    }
}