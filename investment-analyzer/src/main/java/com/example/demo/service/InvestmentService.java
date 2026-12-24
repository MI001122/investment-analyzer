package com.example.demo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.EvaluationDto;
import com.example.demo.entity.Company;
import com.example.demo.entity.FinancialAnalysis;
import com.example.demo.repository.CompanyRepository;
import com.example.demo.repository.FinancialAnalysisRepository;

@Service
public class InvestmentService {

    private final CompanyRepository companyRepository;
    private final FinancialAnalysisRepository analysisRepository;

    public InvestmentService(CompanyRepository companyRepository, FinancialAnalysisRepository analysisRepository) {
        this.companyRepository = companyRepository;
        this.analysisRepository = analysisRepository;
    }

    @Transactional
    public FinancialAnalysis analyzeAndSave(
            String tickerCode, String companyName, String sector, String fiscalYear,
            BigDecimal totalAssets, BigDecimal totalNetAssets, BigDecimal nonControllingInterests,
            BigDecimal prevSales, BigDecimal currSales, BigDecimal netIncome) {

        Company company = companyRepository.findByTickerCode(tickerCode)
                .orElseGet(() -> {
                    Company newCompany = new Company();
                    newCompany.setTickerCode(tickerCode);
                    return newCompany;
                });
        company.setCompanyName(companyName);
        company.setSector(sector);
        company = companyRepository.save(company);

        BigDecimal nci = (nonControllingInterests == null) ? BigDecimal.ZERO : nonControllingInterests;
        BigDecimal equity = totalNetAssets.subtract(nci);
        BigDecimal hundred = new BigDecimal("100");

        // 1. ROE = (当期純利益 / 自己資本) * 100
        BigDecimal roe = calcPercentage(netIncome, equity, hundred);

        // 2. 自己資本比率 = (自己資本 / 総資産) * 100
        BigDecimal equityRatio = calcPercentage(equity, totalAssets, hundred);

        // 3. 売上高成長率 = ((当期売上高 - 前期売上高) / 前期売上高の絶対値) * 100
        BigDecimal salesGrowthRate = BigDecimal.ZERO;
        if (prevSales.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal diff = currSales.subtract(prevSales);
            salesGrowthRate = diff.divide(prevSales.abs(), 6, RoundingMode.HALF_UP)
                    .multiply(hundred)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        // 4. 総資産回転率 = 当期売上高 / 総資産
        BigDecimal assetTurnover = BigDecimal.ZERO;
        if (totalAssets.compareTo(BigDecimal.ZERO) != 0) {
            assetTurnover = currSales.divide(totalAssets, 2, RoundingMode.HALF_UP);
        }

        FinancialAnalysis analysis = new FinancialAnalysis();
        analysis.setCompany(company);
        analysis.setFiscalYear(fiscalYear);
        analysis.setTotalAssets(totalAssets);
        analysis.setTotalNetAssets(totalNetAssets);
        analysis.setNonControllingInterests(nci);
        analysis.setPrevSales(prevSales);
        analysis.setCurrSales(currSales);
        analysis.setNetIncome(netIncome);
        analysis.setRoe(roe);
        analysis.setEquityRatio(equityRatio);
        analysis.setSalesGrowthRate(salesGrowthRate);
        analysis.setAssetTurnover(assetTurnover);
        analysis.setCreatedAt(LocalDateTime.now());

        return analysisRepository.save(analysis);
    }

    private BigDecimal calcPercentage(BigDecimal numerator, BigDecimal denominator, BigDecimal hundred) {
        if (denominator.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return numerator.divide(denominator, 6, RoundingMode.HALF_UP)
                .multiply(hundred)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public EvaluationDto evaluate(FinancialAnalysis a) {
        // 1. ROE（収益性）：10%以上優良、8%以上標準、8%未満注意
        String roeB, roeC, roeM;
        if (a.getRoe().compareTo(new BigDecimal("10.0")) >= 0) {
            roeB = "優良"; roeC = "bg-success"; roeM = "資本効率が非常に高く、投資家にとって魅力的な収益水準です。";
        } else if (a.getRoe().compareTo(new BigDecimal("8.0")) >= 0) {
            roeB = "標準"; roeC = "bg-primary"; roeM = "日本企業の合格水準（8%以上）の資本効率を確保しています。";
        } else {
            roeB = "注意"; roeC = "bg-warning text-dark"; roeM = "資本コスト（8%目安）を下回っており、収益性に課題があります。";
        }

        // 2. 自己資本比率（安全性）：50%以上優良、30%以上標準、30%未満危険
        String eqB, eqC, eqM;
        if (a.getEquityRatio().compareTo(new BigDecimal("50.0")) >= 0) {
            eqB = "優良"; eqC = "bg-success"; eqM = "財務基盤が盤石であり、不況耐性・安全性が高い状態です。";
        } else if (a.getEquityRatio().compareTo(new BigDecimal("30.0")) >= 0) {
            eqB = "標準"; eqC = "bg-primary"; eqM = "標準的な財務健全性を維持しています。";
        } else {
            eqB = "危険"; eqC = "bg-danger"; eqM = "負債比率が高く、金利上昇や業績悪化時のリスクに注意が必要です。";
        }

        // 3. 売上高成長率（成長性）：6%以上優良、0%以上標準、0%未満危険
        String sgB, sgC, sgM;
        if (a.getSalesGrowthRate().compareTo(new BigDecimal("6.0")) >= 0) {
            sgB = "優良"; sgC = "bg-success"; sgM = "高い成長率を維持しており、事業規模の拡大が順調です。";
        } else if (a.getSalesGrowthRate().compareTo(BigDecimal.ZERO) >= 0) {
            sgB = "標準"; sgC = "bg-primary"; sgM = "プラス成長を維持しており、安定した売上推移です。";
        } else {
            sgB = "危険"; sgC = "bg-danger"; sgM = "前期比で減収となっており、業績縮小の懸念があります。";
        }

        // 4. 総資産回転率（効率性）：1.0回以上優良、0.3回以上標準、0.3回未満注意
        String toB, toC, toM;
        if (a.getAssetTurnover().compareTo(new BigDecimal("1.0")) >= 0) {
            toB = "優良"; toC = "bg-success"; toM = "保有資産を効率的に活用して売上を生み出しています。";
        } else if (a.getAssetTurnover().compareTo(new BigDecimal("0.3")) >= 0) {
            toB = "標準"; toC = "bg-primary"; toM = "標準的な資産の回転効率です。";
        } else {
            toB = "注意"; toC = "bg-warning text-dark"; toM = "資産規模に対して売上が少なく、遊休資産等の確認が必要です。";
        }

        return new EvaluationDto(roeB, roeC, roeM, eqB, eqC, eqM, sgB, sgC, sgM, toB, toC, toM);
    }

    public FinancialAnalysis findById(Long id) {
        return analysisRepository.findById(id).orElseThrow();
    }

    public List<FinancialAnalysis> findAllHistory() {
        return analysisRepository.findAllByOrderByIdDesc();
    }

    public void deleteById(Long id) {
        analysisRepository.deleteById(id);
    }
}