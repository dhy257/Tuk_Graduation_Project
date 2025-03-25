package com.graduationwork.back_end.analysis.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
@AllArgsConstructor
public class CategoryDetailResponse {
    private String category;
    private double categoryScore;
    private List<String> usedItems;
    private List<String> wastedItems;
    // 생성자, getter, setter
}
