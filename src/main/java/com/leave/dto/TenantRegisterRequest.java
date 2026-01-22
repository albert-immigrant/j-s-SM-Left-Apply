package com.leave.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TenantRegisterRequest {
    @NotBlank(message = "Tenant ID is required")
    private String tenantId;

    @NotBlank(message = "Display name is required")
    private String displayName;
}
