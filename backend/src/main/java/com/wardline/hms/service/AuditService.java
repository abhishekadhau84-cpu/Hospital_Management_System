package com.wardline.hms.service;

import com.wardline.hms.model.AuditLog;
import com.wardline.hms.repo.AuditRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

/** Writes the audit trail. A failure to write must never break the request itself. */
@Service
public class AuditService {
    private final AuditRepository repo;
    public AuditService(AuditRepository repo) { this.repo = repo; }

    public void record(String actor, String method, String path, int status, String ip, String detail) {
        try {
            AuditLog a = new AuditLog();
            a.setActor(actor); a.setMethod(method); a.setPath(path.length() > 300 ? path.substring(0, 300) : path);
            a.setStatus(status); a.setIp(ip); a.setDetail(detail); a.setCreatedAt(LocalDateTime.now());
            repo.save(a);
        } catch (Exception ignored) { }
    }
}
