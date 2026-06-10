package com.expensetracker.service;

import com.expensetracker.dto.ExpenseDTO;
import com.expensetracker.model.Expense;
import com.expensetracker.model.User;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    public List<ExpenseDTO> getAllExpenses(String email) {
        User user = getUser(email);
        return expenseRepository.findByUserIdOrderByDateDesc(user.getId())
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public ExpenseDTO createExpense(String email, ExpenseDTO dto) {
        User user = getUser(email);

        Expense expense = Expense.builder()
                .user(user)
                .title(dto.getTitle())
                .amount(dto.getAmount())
                .category(dto.getCategory())
                .date(dto.getDate())
                .note(dto.getNote())
                .build();

        return toDTO(expenseRepository.save(expense));
    }

    public ExpenseDTO updateExpense(String email, Long expenseId, ExpenseDTO dto) {
        User user = getUser(email);

        Expense expense = expenseRepository.findByIdAndUserId(expenseId, user.getId())
                .orElseThrow(() -> new AccessDeniedException("Expense not found or access denied"));

        expense.setTitle(dto.getTitle());
        expense.setAmount(dto.getAmount());
        expense.setCategory(dto.getCategory());
        expense.setDate(dto.getDate());
        expense.setNote(dto.getNote());

        return toDTO(expenseRepository.save(expense));
    }

    public void deleteExpense(String email, Long expenseId) {
        User user = getUser(email);

        Expense expense = expenseRepository.findByIdAndUserId(expenseId, user.getId())
                .orElseThrow(() -> new AccessDeniedException("Expense not found or access denied"));

        expenseRepository.delete(expense);
    }

    public List<Map<String, Object>> getSummaryByCategory(String email) {
        User user = getUser(email);
        return expenseRepository.sumByCategory(user.getId());
    }

    // --- helpers ---

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }

    private ExpenseDTO toDTO(Expense expense) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setId(expense.getId());
        dto.setTitle(expense.getTitle());
        dto.setAmount(expense.getAmount());
        dto.setCategory(expense.getCategory());
        dto.setDate(expense.getDate());
        dto.setNote(expense.getNote());
        dto.setCreatedAt(expense.getCreatedAt());
        return dto;
    }
}
