package com.example.demo.controller;

import com.example.demo.dto.AddExpenseRequest;
import com.example.demo.entity.Expense;
import com.example.demo.model.IntegrityLevel;
import com.example.demo.repository.ExpenseRepository;
import com.example.demo.security.BibaGuard;
import com.example.demo.security.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Finance Controller - All operations at TOP_SECRET integrity level
 */
@RestController
@RequestMapping("/api/finances")
@Validated
public class FinanceController {

    private static final IntegrityLevel OBJECT_LEVEL = IntegrityLevel.TOP_SECRET;

    private final ExpenseRepository expenseRepository;

    public FinanceController(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    /**
     * GET /api/finances/audit_expenses
     * Read operation - enforces no read down
     */
    @GetMapping("/audit_expenses")
    public ResponseEntity<List<Expense>> auditExpenses() {
        BibaGuard guard = BibaGuard.forCurrentUser();
        guard.enforceRead(OBJECT_LEVEL);

        List<Expense> expenses = expenseRepository.findAll();
        return ResponseEntity.ok(expenses);
    }

    /**
     * POST /api/finances/add_expense
     * Write operation - enforces no write up
     */
    @PostMapping("/add_expense")
    public ResponseEntity<Expense> addExpense(@Valid @RequestBody AddExpenseRequest request) {
        BibaGuard guard = BibaGuard.forCurrentUser();
        guard.enforceWrite(OBJECT_LEVEL);

        String username = SecurityUtil.getCurrentUsername();

        Expense expense = new Expense();
        expense.setBy(username);
        expense.setAmount(request.getAmount());
        expense.setMemo(request.getMemo());

        Expense saved = expenseRepository.save(expense);

        return ResponseEntity.ok(saved);
    }
}
