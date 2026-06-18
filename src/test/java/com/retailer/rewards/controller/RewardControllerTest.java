package com.retailer.rewards.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RewardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAllRewards_noFilter_returnsAllThreeCustomers() throws Exception {
        mockMvc.perform(get("/api/rewards").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].customerId", containsInAnyOrder(1, 2, 3)))
                .andExpect(jsonPath("$[0].monthlyRewards", is(not(empty()))))
                .andExpect(jsonPath("$[0].totalRewards", greaterThan(0)));
    }

    @Test
    void getCustomerRewards_existingCustomer_returnsCorrectData() throws Exception {
        mockMvc.perform(get("/api/rewards/customer/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.customerName").value("Peter Parker"))
                .andExpect(jsonPath("$.monthlyRewards['2026-01']").value(340))
                .andExpect(jsonPath("$.monthlyRewards['2026-02']").value(144))
                .andExpect(jsonPath("$.monthlyRewards['2026-03']").value(50))
                .andExpect(jsonPath("$.totalRewards").value(534));
    }

    @Test
    void getCustomerRewards_unknownCustomer_returns404() throws Exception {
        mockMvc.perform(get("/api/rewards/customer/999").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void getAllRewards_withDateRange_returnsFilteredResults() throws Exception {
        mockMvc.perform(get("/api/rewards")
                        .param("startDate", "2026-01-01")
                        .param("endDate", "2026-01-31")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].monthlyRewards", aMapWithSize(1)));
    }

    @Test
    void getCustomerRewards_withDateRange_returnsFilteredResults() throws Exception {
        mockMvc.perform(get("/api/rewards/customer/2")
                        .param("startDate", "2026-02-01")
                        .param("endDate", "2026-02-28")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(2))
                .andExpect(jsonPath("$.monthlyRewards['2026-02']").value(250))
                .andExpect(jsonPath("$.totalRewards").value(250));
    }

    @Test
    void getAllRewards_onlyStartDate_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/rewards")
                        .param("startDate", "2026-01-01")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getAllRewards_startDateAfterEndDate_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/rewards")
                        .param("startDate", "2026-03-01")
                        .param("endDate", "2026-01-01")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getAllRewards_invalidDateFormat_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/rewards")
                        .param("startDate", "01-01-2026")
                        .param("endDate", "31-01-2026")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
