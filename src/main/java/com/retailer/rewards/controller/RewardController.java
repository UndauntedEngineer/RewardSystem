package com.retailer.rewards.controller;

import com.retailer.rewards.dto.RewardSummaryDto;
import com.retailer.rewards.service.RewardService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping
    @Operation(summary = "Get rewards for all customers")
    public ResponseEntity<List<RewardSummaryDto>> getAllRewards(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        validateDateRange(startDate, endDate);
        return ResponseEntity.ok(rewardService.getAllRewards(startDate, endDate));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get rewards for a specific customer")
    public ResponseEntity<RewardSummaryDto> getCustomerRewards(
            @PathVariable Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        validateDateRange(startDate, endDate);
        return ResponseEntity.ok(rewardService.getCustomerRewards(customerId, startDate, endDate));
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if ((startDate == null) != (endDate == null)) {
            throw new IllegalArgumentException("startDate and endDate must both be provided or both be omitted");
        }
        if (startDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must not be after endDate");
        }
    }
}
