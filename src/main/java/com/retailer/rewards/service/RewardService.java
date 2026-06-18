package com.retailer.rewards.service;

import com.retailer.rewards.dto.RewardSummaryDto;
import com.retailer.rewards.entity.Transaction;
import com.retailer.rewards.exception.CustomerNotFoundException;
import com.retailer.rewards.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class RewardService {

    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    private final TransactionRepository transactionRepository;

    public RewardService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    int calculatePoints(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.valueOf(50)) <= 0) {
            return 0;
        }
        if (amount.compareTo(BigDecimal.valueOf(100)) <= 0) {
            return amount.subtract(BigDecimal.valueOf(50)).intValue();
        }
        return 50 + amount.subtract(BigDecimal.valueOf(100)).multiply(BigDecimal.valueOf(2)).intValue();
    }

    public List<RewardSummaryDto> getAllRewards(LocalDate startDate, LocalDate endDate) {
        List<Transaction> transactions = (startDate != null)
                ? transactionRepository.findByTransactionDateBetween(startDate, endDate)
                : transactionRepository.findAll();

        return transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getCustomerId))
                .entrySet().stream()
                .map(e -> buildSummary(e.getKey(), e.getValue().get(0).getCustomerName(), e.getValue()))
                .collect(Collectors.toList());
    }

    public RewardSummaryDto getCustomerRewards(Long customerId, LocalDate startDate, LocalDate endDate) {
        List<Transaction> allForCustomer = transactionRepository.findByCustomerId(customerId);
        if (allForCustomer.isEmpty()) {
            throw new CustomerNotFoundException(customerId);
        }

        List<Transaction> transactions = (startDate != null)
                ? transactionRepository.findByCustomerIdAndTransactionDateBetween(customerId, startDate, endDate)
                : allForCustomer;

        String customerName = allForCustomer.get(0).getCustomerName();
        return buildSummary(customerId, customerName, transactions);
    }

    private RewardSummaryDto buildSummary(Long customerId, String customerName, List<Transaction> transactions) {
        Map<String, Integer> monthlyRewards = new TreeMap<>();
        for (Transaction t : transactions) {
            String month = t.getTransactionDate().format(MONTH_FORMATTER);
            monthlyRewards.merge(month, calculatePoints(t.getAmount()), Integer::sum);
        }
        int total = monthlyRewards.values().stream().mapToInt(Integer::intValue).sum();
        return new RewardSummaryDto(customerId, customerName, monthlyRewards, total);
    }
}
