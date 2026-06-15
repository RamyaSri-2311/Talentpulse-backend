package com.talentpulse.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByDepartmentId(Long departmentId);
    List<Employee> findByReportingManagerId(Long reportingManagerId);
    List<Employee> findByGradeId(Long gradeId);
    long countByStatus(Employee.EmployeeStatus status);
    long countByDepartmentId(Long departmentId);
}
