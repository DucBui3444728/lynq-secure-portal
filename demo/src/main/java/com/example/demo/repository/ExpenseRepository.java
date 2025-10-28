package com.example.demo.repository;

import com.example.demo.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA Repository for Expense entities
 */
@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
}
