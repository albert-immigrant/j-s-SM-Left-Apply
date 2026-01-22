package com.leave.config;

import com.leave.model.LeaveType;
import com.leave.model.LeaveTypeEntity;
import com.leave.model.Tenant;
import com.leave.model.User;
import com.leave.repository.LeaveTypeRepository;
import com.leave.repository.TenantRepository;
import com.leave.repository.UserRepository;
import com.leave.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataSeeder {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LeaveTypeRepository leaveTypeRepository;
    private final TenantRepository tenantRepository;

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            try {
                TenantContext.setCurrentTenant(TenantContext.DEFAULT_TENANT);

                // Create test users if they don't exist
                if (userRepository.findByUsername("testuser").isEmpty()) {
                    User normalUser = new User();
                    normalUser.setUsername("testuser");
                    normalUser.setName("Test User");
                    normalUser.setEmail("testuser@example.com");
                    normalUser.setPassword(passwordEncoder.encode("password123"));
                    normalUser.setRole("USER");
                    normalUser.setSupervisorL1("supervisor");
                    normalUser.setSupervisorL2("supervisor");
                    userRepository.save(normalUser);
                    log.info("Created test user: testuser / password123");
                }

                if (userRepository.findByUsername("supervisor").isEmpty()) {
                    User supervisor = new User();
                    supervisor.setUsername("supervisor");
                    supervisor.setName("Test Supervisor");
                    supervisor.setEmail("supervisor@example.com");
                    supervisor.setPassword(passwordEncoder.encode("password123"));
                    supervisor.setRole("L1");
                    supervisor.setSupervisorL1(null);
                    supervisor.setSupervisorL2(null);
                    userRepository.save(supervisor);
                    log.info("Created test supervisor: supervisor / password123");
                }

                if (userRepository.findByUsername("manager").isEmpty()) {
                    User manager = new User();
                    manager.setUsername("manager");
                    manager.setName("Test Manager");
                    manager.setEmail("manager@example.com");
                    manager.setPassword(passwordEncoder.encode("password123"));
                    manager.setRole("L2");
                    manager.setSupervisorL1(null);
                    manager.setSupervisorL2(null);
                    userRepository.save(manager);
                    log.info("Created test L2 manager: manager / password123");
                }

                if (tenantRepository.findByTenantId(TenantContext.DEFAULT_TENANT).isEmpty()) {
                    Tenant tenant = new Tenant();
                    tenant.setTenantId(TenantContext.DEFAULT_TENANT);
                    tenant.setDisplayName("Default Tenant");
                    tenantRepository.save(tenant);
                }

                Arrays.stream(LeaveType.values()).forEach(leaveType -> {
                    leaveTypeRepository.findByCode(leaveType.name()).orElseGet(() -> {
                        LeaveTypeEntity entity = new LeaveTypeEntity();
                        entity.setCode(leaveType.name());
                        entity.setDisplayName(leaveType.getDisplayName());
                        log.info("Seeded leave type: {}", leaveType.getDisplayName());
                        return leaveTypeRepository.save(entity);
                    });
                });

                log.info("==============================================");
                log.info("Base test accounts created:");
                log.info("1. Username: testuser | Password: password123 | Role: USER");
                log.info("2. Username: supervisor | Password: password123 | Role: L1 Supervisor");
                log.info("3. Username: manager | Password: password123 | Role: L2 Supervisor");
                log.info("==============================================");
                log.info("To create additional demo users, run:");
                log.info("  Windows: .\\scripts\\create-demo-users.ps1");
                log.info("  Linux/Mac: ./scripts/create-demo-users.sh");
                log.info("==============================================");

            } finally {
                TenantContext.clear();
            }
        };
    }
}
