package com.graduationwork.back_end.analysis.service;

import com.graduationwork.back_end.analysis.dto.AnalysisSummaryResponse;
import com.graduationwork.back_end.analysis.dto.CategoryDetailResponse;
import com.graduationwork.back_end.receipt.repository.UsedRepository;
import com.graduationwork.back_end.receipt.repository.WastedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final UsedRepository usedRepository;
    private final WastedRepository wastedRepository;

    // 라벨 번호 → 카테고리 한글 이름 매핑 (Integer → String)
    private static final Map<Integer, String> LABEL_MAP = Map.of(
            0, "가공식품",
            1, "간식",
            2, "신선식품",
            3, "어패류",
            4, "유제품",
            5, "육류",
            6, "음료",
            7, "조미식품",
            8, "즉석식품"
    );

    public AnalysisSummaryResponse getSummary(Long userId) {
        Map<String, Integer> used = getCategoryCount(usedRepository.countUsedByCategory(userId));
        Map<String, Integer> wasted = getCategoryCount(wastedRepository.countWastedByCategory(userId));

        Map<String, Double> scoreMap = new HashMap<>();
        int totalUsed = 0, totalWasted = 0;

        for (String categoryStr : union(used.keySet(), wasted.keySet())) {
            int u = used.getOrDefault(categoryStr, 0);
            int w = wasted.getOrDefault(categoryStr, 0);
            int sum = u + w;
            totalUsed += u;
            totalWasted += w;
            double score = sum == 0 ? 0.0 : Math.round(((double) u / sum) * 1000) / 10.0;

            // 정수형 라벨로 변환 후 한글 카테고리 이름으로 매핑
            String labelName;
            try {
                int labelNum = Integer.parseInt(categoryStr);
                labelName = LABEL_MAP.getOrDefault(labelNum, categoryStr);
            } catch (NumberFormatException e) {
                labelName = categoryStr;
            }

            scoreMap.put(labelName, score);
        }

        double totalScore = (totalUsed + totalWasted == 0)
                ? 0.0
                : Math.round(((double) totalUsed / (totalUsed + totalWasted)) * 1000) / 10.0;

        return new AnalysisSummaryResponse(totalScore, scoreMap);
    }

    public CategoryDetailResponse getCategoryDetail(Long userId, String categoryLabel) {
        List<Object[]> usedResult = usedRepository.countUsedByIngredientName(userId, categoryLabel);
        List<Object[]> wastedResult = wastedRepository.countWastedByIngredientName(userId, categoryLabel);

        Map<String, Integer> usedCount = getCategoryCount(usedResult);
        Map<String, Integer> wastedCount = getCategoryCount(wastedResult);

        List<String> usedItems = new ArrayList<>(usedCount.keySet());
        List<String> wastedItems = new ArrayList<>(wastedCount.keySet());

        int totalUsed = usedCount.values().stream().mapToInt(Integer::intValue).sum();
        int totalWasted = wastedCount.values().stream().mapToInt(Integer::intValue).sum();

        double categoryScore = (totalUsed + totalWasted == 0)
                ? 0.0
                : Math.round(((double) totalUsed / (totalUsed + totalWasted)) * 1000) / 10.0;

        // LABEL_MAP 사용해서 이름 변환
        String labelName;
        try {
            int labelNum = Integer.parseInt(categoryLabel);
            labelName = LABEL_MAP.getOrDefault(labelNum, categoryLabel);
        } catch (NumberFormatException e) {
            labelName = categoryLabel;
        }

        return new CategoryDetailResponse(labelName, categoryScore, usedItems, wastedItems);
    }

    private Map<String, Integer> getCategoryCount(List<Object[]> result) {
        Map<String, Integer> map = new HashMap<>();
        for (Object[] row : result) {
            map.put(String.valueOf(row[0]), ((Number) row[1]).intValue());
        }
        return map;
    }

    private Set<String> union(Set<String> a, Set<String> b) {
        Set<String> set = new HashSet<>(a);
        set.addAll(b);
        return set;
    }
}
