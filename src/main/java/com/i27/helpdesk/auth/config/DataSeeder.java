package com.i27.helpdesk.auth.config;

import com.i27.helpdesk.auth.dto.CreateUserRequest;
import com.i27.helpdesk.auth.model.Role;
import com.i27.helpdesk.auth.repository.RoleRepository;
import com.i27.helpdesk.auth.repository.UserRepository;
import com.i27.helpdesk.auth.service.AdminUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds what a fresh database needs before anyone can log in:
 *   1. the three roles the UI knows: ADMIN, AGENT and USER (a student), added if missing;
 *   2. one demo login per role, only when the users table is empty,
 *      so it never touches users created later.
 * Turn it off with APP_SEED_ENABLED=false; change the password with APP_SEED_DEFAULT_PASSWORD.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final List<String> ROLES = List.of("ADMIN", "AGENT", "USER");

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final AdminUserService adminUserService;
    private final boolean seedEnabled;
    private final String seedPassword;

    public DataSeeder(RoleRepository roleRepository,
                      UserRepository userRepository,
                      AdminUserService adminUserService,
                      @Value("${app.seed.enabled:true}") boolean seedEnabled,
                      @Value("${app.seed.default-password:Passw0rd!}") String seedPassword) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.adminUserService = adminUserService;
        this.seedEnabled = seedEnabled;
        this.seedPassword = seedPassword;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled) {
            log.info("Seeding disabled (app.seed.enabled=false).");
            return;
        }

        for (String name : ROLES) {
            if (roleRepository.findByRoleName(name).isEmpty()) {
                Role role = new Role();
                role.setRoleName(name);
                roleRepository.save(role);
                log.info("Added role {}", name);
            }
        }

        if (userRepository.count() > 0) {
            log.info("Users already present: skipping the demo logins.");
            return;
        }

        user("admin@i27helpdesk.in", "Krish (Admin)", "ADMIN");
        user("agent@i27helpdesk.in", "Lalitha (Agent)", "AGENT");
        user("student@i27helpdesk.in", "Ravi (Student)", "USER");

        log.info("Demo logins: admin@i27helpdesk.in (ADMIN), agent@i27helpdesk.in (AGENT), "
                + "student@i27helpdesk.in (USER, a student). Password: {}", seedPassword);
    }

    private void user(String email, String fullName, String role) {
        CreateUserRequest request = new CreateUserRequest();
        request.setEmail(email);
        request.setFullName(fullName);
        request.setPassword(seedPassword);
        request.setRole(role);
        adminUserService.createUser(request);
    }
}
