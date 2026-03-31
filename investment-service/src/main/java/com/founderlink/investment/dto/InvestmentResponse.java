package com.founderlink.investment.dto;

import java.io.Serializable;

public class InvestmentResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long startupId;
    private Long investorId;
    private Double amount;
    private String status;

    public InvestmentResponse() {}

    public InvestmentResponse(Long id, Long startupId,
                               Long investorId, Double amount,
                               String status) {
        this.id = id;
        this.startupId = startupId;
        this.investorId = investorId;
        this.amount = amount;
        this.status = status;
    }

    public Long getId() { return id; }
    public Long getStartupId() { return startupId; }
    public Long getInvestorId() { return investorId; }
    public Double getAmount() { return amount; }
    public String getStatus() { return status; }

    public void setId(Long id) { this.id = id; }
    public void setStartupId(Long s) { this.startupId = s; }
    public void setInvestorId(Long i) { this.investorId = i; }
    public void setAmount(Double amount) { this.amount = amount; }
    public void setStatus(String status) { this.status = status; }
}