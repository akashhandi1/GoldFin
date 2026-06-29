package com.GoldFin.goldfin.dto.audit;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        String username,
        String action,
        String entityType,
        String entityId,
        String details,
        String ipAddress,
        LocalDateTime timestamp
) {
}
