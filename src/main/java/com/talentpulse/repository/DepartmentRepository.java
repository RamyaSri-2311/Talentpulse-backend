package com.talentpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.Department;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
