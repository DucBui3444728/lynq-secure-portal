package com.example.demo.repository;

import com.example.demo.entity.RosterShift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA Repository for RosterShift entities
 */
@Repository
public interface RosterRepository extends JpaRepository<RosterShift, Long> {
}
