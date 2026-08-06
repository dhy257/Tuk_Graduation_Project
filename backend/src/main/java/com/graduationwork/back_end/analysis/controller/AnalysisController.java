package com.graduationwork.back_end.analysis.controller;

import com.graduationwork.back_end.analysis.dto.AnalysisSummaryResponse;
import com.graduationwork.back_end.analysis.dto.CategoryDetailResponse;
import com.graduationwork.back_end.analysis.service.AnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @GetMapping("/summary")
    public AnalysisSummaryResponse getSummary(@RequestParam("user_id") Long userId) {
        return analysisService.getSummary(userId);
    }

    @GetMapping("/category")
    public CategoryDetailResponse getCategoryDetail(@RequestParam("user_id") Long userId,
                                                    @RequestParam("category") String category) {
        return analysisService.getCategoryDetail(userId, category);
    }
}
