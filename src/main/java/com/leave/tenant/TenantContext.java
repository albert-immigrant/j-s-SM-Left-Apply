package com.leave.tenant;

public class TenantContext {

    public static final String DEFAULT_TENANT = "default";

    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    public static void setCurrentTenant(String tenant) {
        if (tenant == null || tenant.isBlank()) {
            CURRENT_TENANT.set(DEFAULT_TENANT);
            return;
        }
        CURRENT_TENANT.set(tenant);
    }

    public static String getCurrentTenant() {
        String tenant = CURRENT_TENANT.get();
        return (tenant == null || tenant.isBlank()) ? DEFAULT_TENANT : tenant;
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
