package com.talentpulse.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.Payslip;

public interface PayslipRepository extends JpaRepository<Payslip, Long> {
    List<Payslip> findByEmployeeIdOrderByPayslipDateDesc(Long employeeId);
    List<Payslip> findByPayrollRunId(Long payrollRunId);
}
