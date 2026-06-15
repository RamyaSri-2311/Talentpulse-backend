package com.talentpulse.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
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
import com.talentpulse.entity.AttendanceRecord;
import com.talentpulse.entity.LeaveApplication;
import com.talentpulse.entity.LeaveBalance;
import com.talentpulse.entity.LeaveType;
import com.talentpulse.service.LeaveService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/leave")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService service;

    // ===== Leave types (admin config) =====
    @GetMapping("/types")
    public List<LeaveType> types() { return service.leaveTypes(); }

    @PostMapping("/types")
    @PreAuthorize("hasRole('ADMIN')")
    public LeaveType createType(@RequestBody LeaveType t) { return service.saveLeaveType(t); }

    // ===== Balances =====
    @GetMapping("/balances/{employeeId}")
    public List<LeaveBalance> balances(@PathVariable Long employeeId) {
        return service.balances(employeeId);
    }

    // ===== Applications =====
    @GetMapping("/applications/employee/{employeeId}")
    public List<LeaveApplication> applications(@PathVariable Long employeeId) {
        return service.applicationsForEmployee(employeeId);
    }

    @GetMapping("/applications/pending")
    @PreAuthorize("hasAnyRole('MANAGER','HRBP','ADMIN')")
    public List<LeaveApplication> pending(@RequestParam(required = false) Long approverId) {
        Long id = approverId != null ? approverId : SecurityUtils.currentUser().getEmployeeId();
        return service.pendingForApprover(id);
    }

    @PostMapping("/applications")
    public LeaveApplication apply(@RequestBody LeaveApplication app) {
        return service.apply(app);
    }

    @PatchMapping("/applications/{id}/approve")
    @PreAuthorize("hasAnyRole('MANAGER','HRBP','ADMIN')")
    public LeaveApplication approve(@PathVariable Long id) {
        return service.decide(id, true, SecurityUtils.currentUser().getEmployeeId());
    }

    @PatchMapping("/applications/{id}/reject")
    @PreAuthorize("hasAnyRole('MANAGER','HRBP','ADMIN')")
    public LeaveApplication reject(@PathVariable Long id) {
        return service.decide(id, false, SecurityUtils.currentUser().getEmployeeId());
    }

    @PatchMapping("/applications/{id}/cancel")
    public LeaveApplication cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    // ===== Attendance =====
    @GetMapping("/attendance/employee/{employeeId}")
    public List<AttendanceRecord> attendance(@PathVariable Long employeeId) {
        return service.attendanceForEmployee(employeeId);
    }

    @GetMapping("/attendance/date")
    @PreAuthorize("hasAnyRole('MANAGER','HRBP','ADMIN')")
    public List<AttendanceRecord> attendanceByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.attendanceForDate(date);
    }

    @PostMapping("/attendance")
    public AttendanceRecord mark(@RequestBody AttendanceRecord record) {
        return service.markAttendance(record);
    }
}
