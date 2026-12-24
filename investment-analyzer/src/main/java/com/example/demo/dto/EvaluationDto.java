package com.example.demo.dto;

public class EvaluationDto {
    private String roeBadge, roeColor, roeComment;
    private String equityBadge, equityColor, equityComment;
    private String salesGrowthBadge, salesGrowthColor, salesGrowthComment;
    private String turnoverBadge, turnoverColor, turnoverComment;

    public EvaluationDto(String roeBadge, String roeColor, String roeComment,
                         String equityBadge, String equityColor, String equityComment,
                         String salesGrowthBadge, String salesGrowthColor, String salesGrowthComment,
                         String turnoverBadge, String turnoverColor, String turnoverComment) {
        this.roeBadge = roeBadge; this.roeColor = roeColor; this.roeComment = roeComment;
        this.equityBadge = equityBadge; this.equityColor = equityColor; this.equityComment = equityComment;
        this.salesGrowthBadge = salesGrowthBadge; this.salesGrowthColor = salesGrowthColor; this.salesGrowthComment = salesGrowthComment;
        this.turnoverBadge = turnoverBadge; this.turnoverColor = turnoverColor; this.turnoverComment = turnoverComment;
    }

    public String getRoeBadge() { return roeBadge; }
    public String getRoeColor() { return roeColor; }
    public String getRoeComment() { return roeComment; }
    public String getEquityBadge() { return equityBadge; }
    public String getEquityColor() { return equityColor; }
    public String getEquityComment() { return equityComment; }
    public String getSalesGrowthBadge() { return salesGrowthBadge; }
    public String getSalesGrowthColor() { return salesGrowthColor; }
    public String getSalesGrowthComment() { return salesGrowthComment; }
    public String getTurnoverBadge() { return turnoverBadge; }
    public String getTurnoverColor() { return turnoverColor; }
    public String getTurnoverComment() { return turnoverComment; }
}