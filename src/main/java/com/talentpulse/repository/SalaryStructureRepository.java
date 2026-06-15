package com.talentpulse.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.SalaryStructure;

public interface SalaryStructureRepository extends JpaRepository<SalaryStructure, Long> {
    Optional<SalaryStructure> findFirstByGradeIdOrderByEffectiveDateDesc(Long gradeId);
}
