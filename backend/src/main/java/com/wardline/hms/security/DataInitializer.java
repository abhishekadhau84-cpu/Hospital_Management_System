package com.wardline.hms.security;

import com.wardline.hms.model.AppUser;
import com.wardline.hms.repo.UserRepository;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin account when the user table is empty. Change its password after first login. */
@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository users; private final PasswordEncoder enc;
    @Value("${admin.email}") private String email;
    @Value("${admin.password}") private String password;
    public DataInitializer(UserRepository u, PasswordEncoder e) { users = u; enc = e; }

    @Override public void run(String... args) {
        if (users.existsByRole(AppUser.Role.ADMIN)) return;
        AppUser a = new AppUser();
        a.setFullName("Administrator"); a.setEmail(email.toLowerCase()); a.setPasswordHash(enc.encode(password));
        a.setRole(AppUser.Role.ADMIN); a.setCreatedAt(LocalDateTime.now());
        users.save(a);
    }
}
