package com.graduationwork.back_end.analysis.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.Map;

@Getter
@AllArgsConstructor
public class AnalysisSummaryResponse {
    private double totalScore;
    private Map<String, Double> categoryScores;
}
