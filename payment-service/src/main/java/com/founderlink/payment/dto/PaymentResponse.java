package com.founderlink.payment.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public class PaymentResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long investmentId;
    private Long senderId;
    private Long receiverId;
    private Double amount;
    private String status;
    private String paymentMethod;
    private LocalDateTime createdAt;

    public PaymentResponse() {}

    public PaymentResponse(Long id, Long investmentId,
                           Long senderId, Long receiverId,
                           Double amount, String status,
                           String paymentMethod,
                           LocalDateTime createdAt) {
        this.id = id;
        this.investmentId = investmentId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.amount = amount;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Long getInvestmentId() { return investmentId; }
    public Long getSenderId() { return senderId; }
    public Long getReceiverId() { return receiverId; }
    public Double getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getPaymentMethod() { return paymentMethod; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setInvestmentId(Long i) { this.investmentId = i; }
    public void setSenderId(Long s) { this.senderId = s; }
    public void setReceiverId(Long r) { this.receiverId = r; }
    public void setAmount(Double amount) { this.amount = amount; }
    public void setStatus(String status) { this.status = status; }
    public void setPaymentMethod(String p) { this.paymentMethod = p; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }
}