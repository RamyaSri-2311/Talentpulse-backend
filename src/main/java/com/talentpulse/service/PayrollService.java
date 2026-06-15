package com.talentpulse.service;

import java.util.List;

import com.talentpulse.entity.PayrollRun;
import com.talentpulse.entity.Payslip;
import com.talentpulse.entity.SalaryStructure;

public interface PayrollService {

    // ===== Salary structures =====
    List<SalaryStructure> structures();

    SalaryStructure saveStructure(SalaryStructure s);

    // ===== Runs =====
    List<PayrollRun> runs();

    PayrollRun getRun(Long id);

    /** Core engine: generates payslips for every active employee for the given period. */
    PayrollRun processRun(int month, int year, Long processedBy);

    PayrollRun updateRunStatus(Long runId, PayrollRun.Status status);

    // ===== Payslips =====
    List<Payslip> payslipsForEmployee(Long employeeId);

    List<Payslip> payslipsForRun(Long runId);
}
