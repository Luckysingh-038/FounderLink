package com.founderlink.investment.client;

/**
 * DTO for Startup Service response
 */
public class StartupResponse {

    private Long id;
    private String name;
    private String industry;
    private Double fundingGoal;
    private String stage;
    private Long founderId;

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getIndustry() { return industry; }
    public Double getFundingGoal() { return fundingGoal; }
    public String getStage() { return stage; }
    public Long getFounderId() { return founderId; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setIndustry(String industry) { this.industry = industry; }
    public void setFundingGoal(Double fundingGoal) { this.fundingGoal = fundingGoal; }
    public void setStage(String stage) { this.stage = stage; }
    public void setFounderId(Long founderId) { this.founderId = founderId; }
}