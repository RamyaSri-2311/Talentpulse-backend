package com.talentpulse.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.talentpulse.entity.AuditLog;

public interface AuditService {

    void record(Long userId, String action, String module);

    Page<AuditLog> findAll(Pageable pageable);

    Page<AuditLog> findByModule(String module, Pageable pageable);
}
