//package com.founderlink.startup.dto;
//
//import java.io.Serializable;
//
//public class StartupResponse implements Serializable {
//
//    private static final long serialVersionUID = 1L;
//
//    private Long id;
//    private String name;
//    private String description;
//    private String industry;
//    private String problemStatement;
//    private String solution;
//    private Double fundingGoal;
//    private String stage;
//    private Long founderId;
//    
//    public StartupResponse() {}
//
//    public StartupResponse(Long id, String name, String description,
//                           String industry, String problemStatement,
//                           String solution, Double fundingGoal,
//                           String stage, Long founderId) {
//        this.id = id;
//        this.name = name;
//        this.description = description;
//        this.industry = industry;
//        this.problemStatement = problemStatement;
//        this.solution = solution;
//        this.fundingGoal = fundingGoal;
//        this.stage = stage;
//        this.founderId = founderId;
//    }
//
//    public Long getId() { return id; }
//    public String getName() { return name; }
//    public String getDescription() { return description; }
//    public String getIndustry() { return industry; }
//    public String getProblemStatement() { return problemStatement; }
//    public String getSolution() { return solution; }
//    public Double getFundingGoal() { return fundingGoal; }
//    public String getStage() { return stage; }
//    public Long getFounderId() { return founderId; }
//
//    public void setId(Long id) { this.id = id; }
//    public void setName(String name) { this.name = name; }
//    public void setDescription(String description) { this.description = description; }
//    public void setIndustry(String industry) { this.industry = industry; }
//    public void setProblemStatement(String p) { this.problemStatement = p; }
//    public void setSolution(String solution) { this.solution = solution; }
//    public void setFundingGoal(Double fundingGoal) { this.fundingGoal = fundingGoal; }
//    public void setStage(String stage) { this.stage = stage; }
//    public void setFounderId(Long founderId) { this.founderId = founderId; }
//}


package com.founderlink.startup.dto;

import java.io.Serializable;

public class StartupResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String description;
    private String industry;
    private String problemStatement;
    private String solution;
    private Double fundingGoal;
    private String stage;
    private Long founderId;

    public StartupResponse() {}

    public StartupResponse(Long id, String name, String description,
                           String industry, String problemStatement,
                           String solution, Double fundingGoal,
                           String stage, Long founderId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.industry = industry;
        this.problemStatement = problemStatement;
        this.solution = solution;
        this.fundingGoal = fundingGoal;
        this.stage = stage;
        this.founderId = founderId;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getIndustry() { return industry; }
    public String getProblemStatement() { return problemStatement; }
    public String getSolution() { return solution; }
    public Double getFundingGoal() { return fundingGoal; }
    public String getStage() { return stage; }
    public Long getFounderId() { return founderId; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String d) { this.description = d; }
    public void setIndustry(String i) { this.industry = i; }
    public void setProblemStatement(String p) { this.problemStatement = p; }
    public void setSolution(String s) { this.solution = s; }
    public void setFundingGoal(Double f) { this.fundingGoal = f; }
    public void setStage(String stage) { this.stage = stage; }
    public void setFounderId(Long f) { this.founderId = f; }
}