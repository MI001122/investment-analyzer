package com.example.demo.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.FinancialAnalysis;
import com.example.demo.service.InvestmentService;

@Controller
public class InvestmentController {

    private final InvestmentService service;

    public InvestmentController(InvestmentService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String inputForm() {
        return "input";
    }

    @PostMapping("/analyze")
    public String analyze(
            @RequestParam String tickerCode,
            @RequestParam String companyName,
            @RequestParam(required = false) String sector,
            @RequestParam String fiscalYear,
            @RequestParam BigDecimal totalAssets,
            @RequestParam BigDecimal totalNetAssets,
            @RequestParam(required = false) BigDecimal nonControllingInterests,
            @RequestParam BigDecimal prevSales,
            @RequestParam BigDecimal currSales,
            @RequestParam BigDecimal netIncome) {

        FinancialAnalysis saved = service.analyzeAndSave(
                tickerCode, companyName, sector, fiscalYear,
                totalAssets, totalNetAssets, nonControllingInterests,
                prevSales, currSales, netIncome);

        return "redirect:/result/" + saved.getId();
    }

    @GetMapping("/result/{id}")
    public String result(@PathVariable Long id, Model model) {
        FinancialAnalysis analysis = service.findById(id);
        model.addAttribute("analysis", analysis);
        model.addAttribute("eval", service.evaluate(analysis));
        return "result";
    }

    @GetMapping("/history")
    public String history(Model model) {
        model.addAttribute("historyList", service.findAllHistory());
        return "history";
    }

    @PostMapping("/history/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteById(id);
        return "redirect:/history";
    }
}