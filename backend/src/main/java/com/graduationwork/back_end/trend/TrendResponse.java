package com.graduationwork.back_end.trend;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TrendResponse {
    private String ingredientName;
    private int lastMonthCount;
    private int thisMonthCount;
    private double growthRate;
}
