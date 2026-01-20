package com.leave.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuditRequest {
    @NotBlank(message = "Auditor is required")
    private String auditor;

    @NotBlank(message = "Action is required")
    private String action; // pass, reject, return

    private String comment;
}
