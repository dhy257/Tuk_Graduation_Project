package com.graduationwork.back_end.trend;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trend")
@RequiredArgsConstructor
public class TrendController {

    private final TrendService trendService;

    @GetMapping("/reason")
    public TrendResponse getTrendReason(@RequestParam("ingredient") String ingredientName) {
        return trendService.getTrendReason(ingredientName);
    }
}
