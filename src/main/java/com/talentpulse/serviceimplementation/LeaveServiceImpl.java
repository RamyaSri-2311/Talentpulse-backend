package com.talentpulse.serviceimplementation;

import com.talentpulse.common.BadRequestException;
import com.talentpulse.common.ResourceNotFoundException;
import com.talentpulse.entity.AttendanceRecord;
import com.talentpulse.entity.LeaveApplication;
import com.talentpulse.entity.LeaveBalance;
import com.talentpulse.entity.LeaveType;
import com.talentpulse.entity.Notification;
import com.talentpulse.repository.AttendanceRecordRepository;
import com.talentpulse.repository.LeaveApplicationRepository;
import com.talentpulse.repository.LeaveBalanceRepository;
import com.talentpulse.repository.LeaveTypeRepository;
import com.talentpulse.repository.UserRepository;
import com.talentpulse.service.LeaveService;
import com.talentpulse.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LeaveServiceImpl implements LeaveService {

    private final LeaveTypeRepository leaveTypeRepo;
    private final LeaveBalanceRepository balanceRepo;
    private final LeaveApplicationRepository applicationRepo;
    private final AttendanceRecordRepository attendanceRepo;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    // ===== Leave types =====
    @Override
    public List<LeaveType> leaveTypes() { return leaveTypeRepo.findAll(); }

    @Override
    public LeaveType saveLeaveType(LeaveType t) { return leaveTypeRepo.save(t); }

    // ===== Balances =====
    @Override
    public List<LeaveBalance> balances(Long employeeId) {
        return balanceRepo.findByEmployeeId(employeeId);
    }

    private LeaveBalance ensureBalance(Long employeeId, Long leaveTypeId, int year) {
        return balanceRepo.findByEmployeeIdAndLeaveTypeIdAndYear(employeeId, leaveTypeId, year)
                .orElseGet(() -> {
                    LeaveType type = leaveTypeRepo.findById(leaveTypeId)
                            .orElseThrow(() -> new ResourceNotFoundException("LeaveType", leaveTypeId));
                    double quota = type.getAnnualQuota() != null ? type.getAnnualQuota() : 0d;
                    return balanceRepo.save(LeaveBalance.builder()
                            .employeeId(employeeId).leaveTypeId(leaveTypeId).year(year)
                            .entitled(quota).taken(0d).pending(0d).balance(quota)
                            .build());
                });
    }

    // ===== Applications =====
    @Override
    public List<LeaveApplication> applicationsForEmployee(Long employeeId) {
        return applicationRepo.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    @Override
    public List<LeaveApplication> pendingForApprover(Long approverId) {
        return applicationRepo.findByApproverIdAndStatus(approverId, LeaveApplication.Status.PENDING);
    }

    @Override
    public LeaveApplication apply(LeaveApplication app) {
        if (app.getFromDate() == null || app.getToDate() == null) {
            throw new BadRequestException("fromDate and toDate are required");
        }
        if (app.getToDate().isBefore(app.getFromDate())) {
            throw new BadRequestException("toDate cannot be before fromDate");
        }
        double days = app.getDaysRequested() != null ? app.getDaysRequested()
                : ChronoUnit.DAYS.between(app.getFromDate(), app.getToDate()) + 1;
        app.setDaysRequested(days);
        app.setStatus(LeaveApplication.Status.PENDING);

        int year = app.getFromDate().getYear();
        LeaveBalance balance = ensureBalance(app.getEmployeeId(), app.getLeaveTypeId(), year);
        if (balance.getBalance() < days) {
            throw new BadRequestException("Insufficient leave balance. Available: " + balance.getBalance());
        }
        balance.setPending(balance.getPending() + days);
        balance.setBalance(balance.getBalance() - days);
        balanceRepo.save(balance);

        LeaveApplication saved = applicationRepo.save(app);
        notifyUserOfEmployee(app.getApproverId(),
                "New leave request awaiting your approval (" + days + " day(s))",
                Notification.Category.LEAVE);
        return saved;
    }

    @Override
    public LeaveApplication decide(Long applicationId, boolean approve, Long approverId) {
        LeaveApplication app = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveApplication", applicationId));
        if (app.getStatus() != LeaveApplication.Status.PENDING) {
            throw new BadRequestException("Only pending applications can be decided");
        }
        int year = app.getFromDate().getYear();
        LeaveBalance balance = ensureBalance(app.getEmployeeId(), app.getLeaveTypeId(), year);
        double days = app.getDaysRequested();

        if (approve) {
            app.setStatus(LeaveApplication.Status.APPROVED);
            balance.setPending(balance.getPending() - days);
            balance.setTaken(balance.getTaken() + days);
        } else {
            app.setStatus(LeaveApplication.Status.REJECTED);
            balance.setPending(balance.getPending() - days);
            balance.setBalance(balance.getBalance() + days);
        }
        if (approverId != null) app.setApproverId(approverId);
        balanceRepo.save(balance);
        LeaveApplication saved = applicationRepo.save(app);

        notifyUserOfEmployee(app.getEmployeeId(),
                "Your leave request has been " + (approve ? "approved" : "rejected"),
                Notification.Category.LEAVE);
        return saved;
    }

    @Override
    public LeaveApplication cancel(Long applicationId) {
        LeaveApplication app = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveApplication", applicationId));
        if (app.getStatus() == LeaveApplication.Status.CANCELLED) return app;
        int year = app.getFromDate().getYear();
        LeaveBalance balance = ensureBalance(app.getEmployeeId(), app.getLeaveTypeId(), year);
        double days = app.getDaysRequested();
        if (app.getStatus() == LeaveApplication.Status.PENDING) {
            balance.setPending(balance.getPending() - days);
            balance.setBalance(balance.getBalance() + days);
        } else if (app.getStatus() == LeaveApplication.Status.APPROVED) {
            balance.setTaken(balance.getTaken() - days);
            balance.setBalance(balance.getBalance() + days);
        }
        balanceRepo.save(balance);
        app.setStatus(LeaveApplication.Status.CANCELLED);
        return applicationRepo.save(app);
    }

    // ===== Attendance =====
    @Override
    public List<AttendanceRecord> attendanceForEmployee(Long employeeId) {
        return attendanceRepo.findByEmployeeIdOrderByDateDesc(employeeId);
    }

    @Override
    public List<AttendanceRecord> attendanceForDate(LocalDate date) {
        return attendanceRepo.findByDate(date);
    }

    @Override
    public AttendanceRecord markAttendance(AttendanceRecord record) {
        if (record.getDate() == null) record.setDate(LocalDate.now());
        if (record.getCheckIn() != null && record.getCheckOut() != null && record.getWorkingHours() == null) {
            long minutes = Duration.between(record.getCheckIn(), record.getCheckOut()).toMinutes();
            record.setWorkingHours(Math.round(minutes / 6.0) / 10.0); // hours, 1 decimal
        }
        return attendanceRepo.findByEmployeeIdAndDate(record.getEmployeeId(), record.getDate())
                .map(existing -> {
                    existing.setCheckIn(record.getCheckIn());
                    existing.setCheckOut(record.getCheckOut());
                    existing.setWorkingHours(record.getWorkingHours());
                    if (record.getStatus() != null) existing.setStatus(record.getStatus());
                    return attendanceRepo.save(existing);
                })
                .orElseGet(() -> attendanceRepo.save(record));
    }

    private void notifyUserOfEmployee(Long employeeOrUserId, String message, Notification.Category category) {
        if (employeeOrUserId == null) return;
        // approverId / employeeId map to Employee; resolve their login user for the alert.
        Long userId = userRepository.findByEmployeeId(employeeOrUserId)
                .map(u -> u.getUserId())
                .orElse(employeeOrUserId);
        notificationService.notify(userId, message, category);
    }

    @Override
    public int currentYear() {
        return Year.now().getValue();
    }
}
