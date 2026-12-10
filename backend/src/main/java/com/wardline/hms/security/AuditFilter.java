package com.wardline.hms.security;

import com.wardline.hms.service.AuditService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Logs every change (POST, PUT, PATCH, DELETE) and every read of an individual patient record. */
public class AuditFilter extends OncePerRequestFilter {
    private final AuditService audit;
    public AuditFilter(AuditService audit) { this.audit = audit; }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        chain.doFilter(req, res);
        String m = req.getMethod(), p = req.getRequestURI();
        if (!p.startsWith("/api/") || m.equals("OPTIONS") || p.equals("/api/auth/login")) return;
        boolean sensitiveRead = m.equals("GET") && (p.matches("/api/patients/\\d+(/.*)?") || p.equals("/api/me/export") || p.startsWith("/api/admin/"));
        if (m.equals("GET") && !sensitiveRead) return;
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        String actor = a == null || a.getName() == null ? "anonymous" : a.getName();
        audit.record(actor, m, p, res.getStatus(), req.getRemoteAddr(), null);
    }
}
