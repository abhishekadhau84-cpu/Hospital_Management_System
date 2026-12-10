package com.wardline.hms.security;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Locks an email for 15 minutes after 5 wrong passwords. Kept in memory, so it resets when the server restarts. */
@Component
public class LoginGuard {
    private static final int MAX_FAILS = 5;
    private static final long LOCK_SECONDS = 15 * 60;
    private record State(int fails, Instant lockedUntil) {}
    private final ConcurrentHashMap<String, State> states = new ConcurrentHashMap<>();

    public boolean isLocked(String email) {
        State s = states.get(email.toLowerCase());
        return s != null && s.lockedUntil() != null && s.lockedUntil().isAfter(Instant.now());
    }
    public void fail(String email) {
        states.merge(email.toLowerCase(), new State(1, null), (old, n) -> {
            int f = (old.lockedUntil() != null && old.lockedUntil().isBefore(Instant.now()) ? 0 : old.fails()) + 1;
            return f >= MAX_FAILS ? new State(0, Instant.now().plusSeconds(LOCK_SECONDS)) : new State(f, null);
        });
    }
    public void ok(String email) { states.remove(email.toLowerCase()); }
}
