package com.retailer.rewards.dto;

import java.util.Map;

public record RewardSummaryDto(
        Long customerId,
        String customerName,
        Map<String, Integer> monthlyRewards,
        int totalRewards
) {}
