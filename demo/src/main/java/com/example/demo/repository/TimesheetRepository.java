package com.example.demo.repository;

import com.example.demo.entity.TimesheetEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA Repository for TimesheetEntry entities
 */
@Repository
public interface TimesheetRepository extends JpaRepository<TimesheetEntry, Long> {
}
