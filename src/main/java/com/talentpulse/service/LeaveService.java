package com.talentpulse.service;

import java.time.LocalDate;
import java.util.List;

import com.talentpulse.entity.AttendanceRecord;
import com.talentpulse.entity.LeaveApplication;
import com.talentpulse.entity.LeaveBalance;
import com.talentpulse.entity.LeaveType;

public interface LeaveService {

    // ===== Leave types =====
    List<LeaveType> leaveTypes();

    LeaveType saveLeaveType(LeaveType t);

    // ===== Balances =====
    List<LeaveBalance> balances(Long employeeId);

    // ===== Applications =====
    List<LeaveApplication> applicationsForEmployee(Long employeeId);

    List<LeaveApplication> pendingForApprover(Long approverId);

    LeaveApplication apply(LeaveApplication app);

    LeaveApplication decide(Long applicationId, boolean approve, Long approverId);

    LeaveApplication cancel(Long applicationId);

    // ===== Attendance =====
    List<AttendanceRecord> attendanceForEmployee(Long employeeId);

    List<AttendanceRecord> attendanceForDate(LocalDate date);

    AttendanceRecord markAttendance(AttendanceRecord record);

    int currentYear();
}
