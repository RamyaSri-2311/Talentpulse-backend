package com.talentpulse.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.talentpulse.config.SecurityUtils;
import com.talentpulse.entity.PayrollRun;
import com.talentpulse.entity.Payslip;
import com.talentpulse.entity.SalaryStructure;
import com.talentpulse.service.PayrollService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService service;

    // ===== Salary structures (admin) =====
    @GetMapping("/structures")
    @PreAuthorize("hasAnyRole('ADMIN','PAYROLL')")
    public List<SalaryStructure> structures() { return service.structures(); }

    @PostMapping("/structures")
    @PreAuthorize("hasRole('ADMIN')")
    public SalaryStructure createStructure(@RequestBody SalaryStructure s) { return service.saveStructure(s); }

    // ===== Runs (payroll executive) =====
    @GetMapping("/runs")
    @PreAuthorize("hasAnyRole('ADMIN','PAYROLL')")
    public List<PayrollRun> runs() { return service.runs(); }

    @GetMapping("/runs/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PAYROLL')")
    public PayrollRun run(@PathVariable Long id) { return service.getRun(id); }

    @PostMapping("/runs/process")
    @PreAuthorize("hasAnyRole('ADMIN','PAYROLL')")
    public PayrollRun process(@RequestParam int month, @RequestParam int year) {
        return service.processRun(month, year, SecurityUtils.currentUserId());
    }

    @PatchMapping("/runs/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','PAYROLL')")
    public PayrollRun updateStatus(@PathVariable Long id, @RequestParam PayrollRun.Status status) {
        return service.updateRunStatus(id, status);
    }

    @GetMapping("/runs/{id}/payslips")
    @PreAuthorize("hasAnyRole('ADMIN','PAYROLL')")
    public List<Payslip> runPayslips(@PathVariable Long id) { return service.payslipsForRun(id); }

    // ===== Payslips (self-service) =====
    @GetMapping("/payslips/employee/{employeeId}")
    public List<Payslip> payslips(@PathVariable Long employeeId) {
        return service.payslipsForEmployee(employeeId);
    }
}
