package com.GoldFin.goldfin.service;

import com.GoldFin.goldfin.entity.AuditLog;
import com.GoldFin.goldfin.repository.AuditLogRepository;
import com.GoldFin.goldfin.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Persists audit-trail entries (who did what, when, from where).
 */
@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String action, String entityType, Object entityId, String details) {
        AuditLog log = new AuditLog();
        log.setUsername(SecurityUtils.currentUsername());
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId == null ? null : String.valueOf(entityId));
        log.setDetails(details);
        log.setIpAddress(currentIp());
        auditLogRepository.save(log);
    }

    public Page<AuditLog> list(Pageable pageable) {
        return auditLogRepository.findAllByOrderByTimestampDesc(pageable);
    }

    private String currentIp() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                String xff = attrs.getRequest().getHeader("X-Forwarded-For");
                return xff != null ? xff.split(",")[0] : attrs.getRequest().getRemoteAddr();
            }
        } catch (Exception ignored) {
        }
        return "n/a";
    }
}
