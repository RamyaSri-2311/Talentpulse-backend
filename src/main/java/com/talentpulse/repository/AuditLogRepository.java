package com.talentpulse.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    Page<AuditLog> findByModule(String module, Pageable pageable);
    Page<AuditLog> findByUserId(Long userId, Pageable pageable);
}
