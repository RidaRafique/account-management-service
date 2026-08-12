package com.company.accountmanagement.config;

import com.company.accountmanagement.entity.AppUser;
import com.company.accountmanagement.entity.UserRole;
import com.company.accountmanagement.entity.UserStatus;
import com.company.accountmanagement.repository.AppUserRepository;
import com.company.accountmanagement.util.PasswordEncoder;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;

@ApplicationScoped
public class AdminUserSeeder {

    private static final Logger log = Logger.getLogger(AdminUserSeeder.class);

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @ConfigProperty(name = "app.bootstrap-admin.enabled", defaultValue = "true")
    boolean enabled;

    @ConfigProperty(name = "app.bootstrap-admin.username", defaultValue = "admin")
    String username;

    @ConfigProperty(name = "app.bootstrap-admin.email", defaultValue = "admin@company.com")
    String email;

    @ConfigProperty(name = "app.bootstrap-admin.full-name", defaultValue = "System Administrator")
    String fullName;

    @ConfigProperty(name = "app.bootstrap-admin.phone-number", defaultValue = "")
    String phoneNumber;

    @ConfigProperty(name = "app.bootstrap-admin.password", defaultValue = "ChangeMe123!")
    String password;

    @Inject
    public AdminUserSeeder(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    void onStart(@Observes StartupEvent event) {
        if (!enabled) {
            return;
        }

        if (appUserRepository.existsByRole(UserRole.ADMIN)) {
            return;
        }

        if (appUserRepository.existsByUsernameIgnoreCaseOrEmailIgnoreCase(username, email)) {
            log.warnf("Skipping admin seed because username or email already exists: %s / %s", username, email);
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        try {
            appUserRepository.save(AppUser.builder()
                    .username(username)
                    .passwordHash(passwordEncoder.encode(password))
                    .email(email)
                    .phoneNumber(phoneNumber.isBlank() ? null : phoneNumber)
                    .fullName(fullName)
                    .role(UserRole.ADMIN)
                    .status(UserStatus.ACTIVE)
                    .createdAt(now)
                    .updatedAt(now)
                    .build());
            log.infof("Seeded default admin user: %s (%s)", username, email);
        } catch (PersistenceException e) {
            log.warnf("Skipping admin seed because it already exists or could not be inserted: %s (%s) — %s", username, email, e.getMessage());
        }
    }
}
