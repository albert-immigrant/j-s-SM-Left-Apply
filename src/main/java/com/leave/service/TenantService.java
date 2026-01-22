package com.leave.service;

import com.leave.dto.TenantRegisterRequest;
import com.leave.dto.TenantResponse;
import com.leave.model.Tenant;
import com.leave.repository.TenantRepository;
import com.leave.tenant.TenantContext;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;
    private final JdbcTemplate jdbcTemplate;

    private static final Logger log = LoggerFactory.getLogger(TenantService.class);

    private static final List<String> TENANT_TABLES = List.of(
            "leaves",
            "users",
            "leave_types",
            "audit_records"
    );

    @PostConstruct
    private void ensureDefaultTablesExist() {
        createTenantTables(TenantContext.DEFAULT_TENANT);
    }

    @Transactional
    public TenantResponse registerTenant(TenantRegisterRequest request) {
        TenantContext.setCurrentTenant(TenantContext.DEFAULT_TENANT);
        try {
            tenantRepository.findByTenantId(request.getTenantId()).ifPresent(t -> {
                throw new IllegalArgumentException("Tenant already exists: " + request.getTenantId());
            });

            Tenant tenant = new Tenant();
            tenant.setTenantId(request.getTenantId());
            tenant.setDisplayName(request.getDisplayName());
            Tenant saved = tenantRepository.save(tenant);
            createTenantTables(saved.getTenantId());
            return new TenantResponse(saved.getId(), saved.getTenantId(), saved.getDisplayName(), saved.getCreatedAt());
        } finally {
            TenantContext.clear();
        }
    }

    private void createTenantTables(String tenantId) {
        TENANT_TABLES.forEach(base -> {
            String defaultTable = "tb_" + TenantContext.DEFAULT_TENANT + "_" + base;
            String targetTable = "tb_" + tenantId + "_" + base;
            String ddl = String.format("CREATE TABLE IF NOT EXISTS %s LIKE %s", targetTable, defaultTable);
            try {
                jdbcTemplate.execute(ddl);
            } catch (DataAccessException ex) {
                log.warn("Could not create tenant table {} using {}: {}", targetTable, defaultTable, ex.getMessage());
            }
        });
    }
}
