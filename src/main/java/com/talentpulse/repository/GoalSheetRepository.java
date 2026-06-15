package com.talentpulse.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.GoalSheet;

public interface GoalSheetRepository extends JpaRepository<GoalSheet, Long> {
    List<GoalSheet> findByEmployeeId(Long employeeId);
    List<GoalSheet> findByManagerId(Long managerId);
    List<GoalSheet> findByCycleId(Long cycleId);
}
