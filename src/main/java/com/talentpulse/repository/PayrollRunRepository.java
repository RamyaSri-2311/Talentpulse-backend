package com.talentpulse.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.PayrollRun;

public interface PayrollRunRepository extends JpaRepository<PayrollRun, Long> {
    Optional<PayrollRun> findByMonthAndYear(Integer month, Integer year);
}
