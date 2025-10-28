package com.example.demo.repository;

import com.example.demo.entity.MeetingMinutes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * JPA Repository for MeetingMinutes entities
 */
@Repository
public interface MeetingRepository extends JpaRepository<MeetingMinutes, Long> {
}
