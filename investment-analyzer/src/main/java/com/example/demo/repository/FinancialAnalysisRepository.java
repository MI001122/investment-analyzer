package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.FinancialAnalysis;

public interface FinancialAnalysisRepository extends JpaRepository<FinancialAnalysis, Long> {
    List<FinancialAnalysis> findAllByOrderByIdDesc();
}