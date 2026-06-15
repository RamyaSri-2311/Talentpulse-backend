package com.talentpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.LeaveType;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, Long> {
}
