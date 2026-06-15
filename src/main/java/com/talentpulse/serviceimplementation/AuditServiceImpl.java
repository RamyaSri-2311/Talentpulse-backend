package com.talentpulse.serviceimplementation;

import com.talentpulse.entity.AuditLog;
import com.talentpulse.repository.AuditLogRepository;
import com.talentpulse.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public void record(Long userId, String action, String module) {
        auditLogRepository.save(AuditLog.builder()
                .userId(userId)
                .action(action)
                .module(module)
                .build());
    }

    @Override
    public Page<AuditLog> findAll(Pageable pageable) {
        return auditLogRepository.findAll(pageable);
    }

    @Override
    public Page<AuditLog> findByModule(String module, Pageable pageable) {
        return auditLogRepository.findByModule(module, pageable);
    }
}
