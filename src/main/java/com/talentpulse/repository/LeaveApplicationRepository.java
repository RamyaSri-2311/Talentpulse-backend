package com.talentpulse.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.LeaveApplication;

public interface LeaveApplicationRepository extends JpaRepository<LeaveApplication, Long> {
    List<LeaveApplication> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
    List<LeaveApplication> findByApproverIdAndStatus(Long approverId, LeaveApplication.Status status);
    List<LeaveApplication> findByStatus(LeaveApplication.Status status);
}
