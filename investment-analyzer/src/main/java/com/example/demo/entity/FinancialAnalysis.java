package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "financial_analyses")
public class FinancialAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String fiscalYear;

    // 入力財務データ（誤差防止のためBigDecimal）
    @Column(precision = 15, scale = 2) private BigDecimal totalAssets;
    @Column(precision = 15, scale = 2) private BigDecimal totalNetAssets;
    @Column(precision = 15, scale = 2) private BigDecimal nonControllingInterests;
    @Column(precision = 15, scale = 2) private BigDecimal prevSales;
    @Column(precision = 15, scale = 2) private BigDecimal currSales;
    @Column(precision = 15, scale = 2) private BigDecimal netIncome;

    // 分析結果指標
    @Column(precision = 10, scale = 2) private BigDecimal roe;
    @Column(precision = 10, scale = 2) private BigDecimal equityRatio;
    @Column(precision = 10, scale = 2) private BigDecimal salesGrowthRate;
    @Column(precision = 10, scale = 2) private BigDecimal assetTurnover;

    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }
    public String getFiscalYear() { return fiscalYear; }
    public void setFiscalYear(String fiscalYear) { this.fiscalYear = fiscalYear; }
    public BigDecimal getTotalAssets() { return totalAssets; }
    public void setTotalAssets(BigDecimal totalAssets) { this.totalAssets = totalAssets; }
    public BigDecimal getTotalNetAssets() { return totalNetAssets; }
    public void setTotalNetAssets(BigDecimal totalNetAssets) { this.totalNetAssets = totalNetAssets; }
    public BigDecimal getNonControllingInterests() { return nonControllingInterests; }
    public void setNonControllingInterests(BigDecimal nonControllingInterests) { this.nonControllingInterests = nonControllingInterests; }
    public BigDecimal getPrevSales() { return prevSales; }
    public void setPrevSales(BigDecimal prevSales) { this.prevSales = prevSales; }
    public BigDecimal getCurrSales() { return currSales; }
    public void setCurrSales(BigDecimal currSales) { this.currSales = currSales; }
    public BigDecimal getNetIncome() { return netIncome; }
    public void setNetIncome(BigDecimal netIncome) { this.netIncome = netIncome; }
    public BigDecimal getRoe() { return roe; }
    public void setRoe(BigDecimal roe) { this.roe = roe; }
    public BigDecimal getEquityRatio() { return equityRatio; }
    public void setEquityRatio(BigDecimal equityRatio) { this.equityRatio = equityRatio; }
    public BigDecimal getSalesGrowthRate() { return salesGrowthRate; }
    public void setSalesGrowthRate(BigDecimal salesGrowthRate) { this.salesGrowthRate = salesGrowthRate; }
    public BigDecimal getAssetTurnover() { return assetTurnover; }
    public void setAssetTurnover(BigDecimal assetTurnover) { this.assetTurnover = assetTurnover; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}