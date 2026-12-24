package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.EvaluationDto;
import com.example.demo.entity.Company;
import com.example.demo.entity.FinancialAnalysis;
import com.example.demo.repository.CompanyRepository;
import com.example.demo.repository.FinancialAnalysisRepository;

@ExtendWith(MockitoExtension.class)
class InvestmentServiceTest {

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private FinancialAnalysisRepository analysisRepository;

    @InjectMocks
    private InvestmentService service;

    @Test
    @DisplayName("正常系：新規企業のマスタ登録とBigDecimalによる4指標の正確な計算・四捨五入")
    void testAnalyzeAndSave_NewCompany() {
        // 新規企業（DBに未登録）を想定
        when(companyRepository.findByTickerCode("7203")).thenReturn(Optional.empty());
        when(companyRepository.save(any(Company.class))).thenAnswer(i -> i.getArgument(0));
        when(analysisRepository.save(any(FinancialAnalysis.class))).thenAnswer(i -> i.getArgument(0));

        // 実行：総資産1000, 純資産合計600, 非支配株主持分100 -> 自己資本500
        // 前期売上1000, 当期売上1060, 当期純利益50
        FinancialAnalysis result = service.analyzeAndSave(
                "7203", "テスト自動車", "輸送用機器", "2026年3月期",
                new BigDecimal("1000"), new BigDecimal("600"), new BigDecimal("100"),
                new BigDecimal("1000"), new BigDecimal("1060"), new BigDecimal("50")
        );

        // 検証（企業マスタ）
        assertEquals("7203", result.getCompany().getTickerCode());
        assertEquals("テスト自動車", result.getCompany().getCompanyName());

        // 検証（4指標：BigDecimalの数値一致をcompareToで確認）
        assertEquals(0, new BigDecimal("10.00").compareTo(result.getRoe()));             // 50 / 500 * 100 = 10.00%
        assertEquals(0, new BigDecimal("50.00").compareTo(result.getEquityRatio()));     // 500 / 1000 * 100 = 50.00%
        assertEquals(0, new BigDecimal("6.00").compareTo(result.getSalesGrowthRate()));  // (1060 - 1000) / 1000 * 100 = 6.00%
        assertEquals(0, new BigDecimal("1.06").compareTo(result.getAssetTurnover()));    // 1060 / 1000 = 1.06回
    }

    @Test
    @DisplayName("正常系：既存企業マスタの名寄せと非支配株主持分がnull(空欄)の場合の計算")
    void testAnalyzeAndSave_ExistingCompanyAndNullNci() {
        // 既に登録済みの企業マスタを用意
        Company existingCompany = new Company();
        existingCompany.setId(1L);
        existingCompany.setTickerCode("9999");
        existingCompany.setCompanyName("旧社名");

        when(companyRepository.findByTickerCode("9999")).thenReturn(Optional.of(existingCompany));
        when(companyRepository.save(any(Company.class))).thenAnswer(i -> i.getArgument(0));
        when(analysisRepository.save(any(FinancialAnalysis.class))).thenAnswer(i -> i.getArgument(0));

        // 非支配株主持分を null で渡し、端数が出る数値で四捨五入(HALF_UP)を検証
        FinancialAnalysis result = service.analyzeAndSave(
                "9999", "新社名株式会社", "情報・通信", "2026年3月期",
                new BigDecimal("300"), new BigDecimal("100"), null,
                new BigDecimal("300"), new BigDecimal("310"), new BigDecimal("8")
        );

        // 既存マスタのIDが引き継がれ、社名が更新されていること
        assertEquals(1L, result.getCompany().getId());
        assertEquals("新社名株式会社", result.getCompany().getCompanyName());

        // 計算結果と四捨五入の検証
        assertEquals(0, new BigDecimal("8.00").compareTo(result.getRoe()));             // 8 / 100 * 100 = 8.00%
        assertEquals(0, new BigDecimal("33.33").compareTo(result.getEquityRatio()));     // 100 / 300 * 100 = 33.333... -> 33.33%
        assertEquals(0, new BigDecimal("3.33").compareTo(result.getSalesGrowthRate()));  // 10 / 300 * 100 = 3.333... -> 3.33%
        assertEquals(0, new BigDecimal("1.03").compareTo(result.getAssetTurnover()));    // 310 / 300 = 1.033... -> 1.03回
    }

    @Test
    @DisplayName("異常系・境界値：分母（総資産・自己資本・前期売上高）が0でもゼロ除算にならず0を返すこと")
    void testZeroDivisionSafety() {
        when(companyRepository.findByTickerCode("0000")).thenReturn(Optional.empty());
        when(companyRepository.save(any(Company.class))).thenAnswer(i -> i.getArgument(0));
        when(analysisRepository.save(any(FinancialAnalysis.class))).thenAnswer(i -> i.getArgument(0));

        // 総資産=0、自己資本=0（純資産100 - 非支配100）、前期売上=0
        FinancialAnalysis result = service.analyzeAndSave(
                "0000", "ゼロ除算テスト", "その他", "2026年3月期",
                BigDecimal.ZERO, new BigDecimal("100"), new BigDecimal("100"),
                BigDecimal.ZERO, new BigDecimal("500"), new BigDecimal("50")
        );

        assertEquals(0, BigDecimal.ZERO.compareTo(result.getRoe()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getEquityRatio()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getSalesGrowthRate()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getAssetTurnover()));
    }

    @Test
    @DisplayName("評価ロジック：すべての指標が「優良」の境界値を満たす場合の判定")
    void testEvaluate_AllExcellent() {
        FinancialAnalysis a = new FinancialAnalysis();
        a.setRoe(new BigDecimal("10.00"));            // 10%以上 -> 優良
        a.setEquityRatio(new BigDecimal("50.00"));    // 50%以上 -> 優良
        a.setSalesGrowthRate(new BigDecimal("6.00")); // 6%以上 -> 優良
        a.setAssetTurnover(new BigDecimal("1.00"));   // 1.0回以上 -> 優良

        EvaluationDto eval = service.evaluate(a);

        assertEquals("優良", eval.getRoeBadge());
        assertEquals("bg-success", eval.getRoeColor());
        assertEquals("優良", eval.getEquityBadge());
        assertEquals("優良", eval.getSalesGrowthBadge());
        assertEquals("優良", eval.getTurnoverBadge());
    }

    @Test
    @DisplayName("評価ロジック：すべての指標が「標準」の境界値を満たす場合の判定")
    void testEvaluate_AllStandard() {
        FinancialAnalysis a = new FinancialAnalysis();
        a.setRoe(new BigDecimal("8.00"));             // 8%以上10%未満 -> 標準
        a.setEquityRatio(new BigDecimal("30.00"));    // 30%以上50%未満 -> 標準
        a.setSalesGrowthRate(new BigDecimal("0.00")); // 0%以上6%未満 -> 標準
        a.setAssetTurnover(new BigDecimal("0.30"));   // 0.3回以上1.0回未満 -> 標準

        EvaluationDto eval = service.evaluate(a);

        assertEquals("標準", eval.getRoeBadge());
        assertEquals("bg-primary", eval.getRoeColor());
        assertEquals("標準", eval.getEquityBadge());
        assertEquals("標準", eval.getSalesGrowthBadge());
        assertEquals("標準", eval.getTurnoverBadge());
    }

    @Test
    @DisplayName("評価ロジック：すべての指標が基準未満の場合の「注意・危険」判定")
    void testEvaluate_AllCautionOrDanger() {
        FinancialAnalysis a = new FinancialAnalysis();
        a.setRoe(new BigDecimal("7.99"));              // 8%未満 -> 注意（黄色）
        a.setEquityRatio(new BigDecimal("29.99"));     // 30%未満 -> 危険（赤色）
        a.setSalesGrowthRate(new BigDecimal("-0.01")); // 0%未満 -> 危険（赤色）
        a.setAssetTurnover(new BigDecimal("0.29"));    // 0.3回未満 -> 注意（黄色）

        EvaluationDto eval = service.evaluate(a);

        assertEquals("注意", eval.getRoeBadge());
        assertEquals("bg-warning text-dark", eval.getRoeColor());
        assertEquals("危険", eval.getEquityBadge());
        assertEquals("bg-danger", eval.getEquityColor());
        assertEquals("危険", eval.getSalesGrowthBadge());
        assertEquals("bg-danger", eval.getSalesGrowthColor());
        assertEquals("注意", eval.getTurnoverBadge());
        assertEquals("bg-warning text-dark", eval.getTurnoverColor());
    }
}