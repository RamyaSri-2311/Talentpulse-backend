package com.talentpulse.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.HRReport;

public interface HRReportRepository extends JpaRepository<HRReport, Long> {
}
