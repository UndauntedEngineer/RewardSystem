package com.retailer.rewards.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class RewardServiceTest {

    private final RewardService rewardService = new RewardService(null);

    @Test
    void noPointsBelowLowerThreshold() {
        assertThat(rewardService.calculatePoints(new BigDecimal("40"))).isEqualTo(0);
    }

    @Test
    void noPointsAtLowerThreshold() {
        assertThat(rewardService.calculatePoints(new BigDecimal("50"))).isEqualTo(0);
    }

    @Test
    void onePointPerDollarBetweenThresholds() {
        assertThat(rewardService.calculatePoints(new BigDecimal("75"))).isEqualTo(25);
    }

    @Test
    void fiftyPointsAtUpperThreshold() {
        assertThat(rewardService.calculatePoints(new BigDecimal("100"))).isEqualTo(50);
    }

    @Test
    void twoPointsPerDollarAboveUpperThreshold() {
        // 50 pts for $50-$100 range + 2*20 for $20 above $100
        assertThat(rewardService.calculatePoints(new BigDecimal("120"))).isEqualTo(90);
    }

    @Test
    void pointsAccumulateCorrectlyAcrossBothTiers() {
        assertThat(rewardService.calculatePoints(new BigDecimal("150"))).isEqualTo(150);
    }
}
