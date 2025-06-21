package com.graduationwork.back_end.trend;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TrendService {

    private final TrendRepository trendRepository;

    public TrendResponse getTrendReason(String ingredientName) {
        Object raw = trendRepository.findPurchaseStatsForIngredient(ingredientName);

        if (raw == null) {
            return new TrendResponse(ingredientName, 0, 0, 0.0);
        }

        Object[] row = (Object[]) raw;

        int lastMonthCount = row[0] != null ? ((Number) row[0]).intValue() : 0;
        int thisMonthCount = row[1] != null ? ((Number) row[1]).intValue() : 0;

        double growthRate;
        if (lastMonthCount == 0 && thisMonthCount > 0) {
            growthRate = 100.0;
        } else if (lastMonthCount == 0) {
            growthRate = 0.0;
        } else {
            growthRate = ((double)(thisMonthCount - lastMonthCount) / lastMonthCount) * 100.0;
        }

        growthRate = Math.round(growthRate);

        return new TrendResponse(ingredientName, lastMonthCount, thisMonthCount, growthRate);
    }





}
