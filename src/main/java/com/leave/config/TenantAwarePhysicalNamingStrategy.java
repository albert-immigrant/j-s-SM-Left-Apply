package com.leave.config;

import com.leave.tenant.TenantContext;
import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

public class TenantAwarePhysicalNamingStrategy extends PhysicalNamingStrategyStandardImpl {

    private static final String TABLE_PREFIX = "tb_";

    @Override
    public Identifier toPhysicalTableName(Identifier name, JdbcEnvironment context) {
        if (name == null) {
            return null;
        }
        Identifier baseName = super.toPhysicalTableName(name, context);
        String tenant = TenantContext.getCurrentTenant();
        String normalized = TABLE_PREFIX + tenant + "_" + baseName.getText();
        return Identifier.toIdentifier(normalized, baseName.isQuoted());
    }
}
