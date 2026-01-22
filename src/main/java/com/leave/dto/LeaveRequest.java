package com.leave.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import com.leave.model.LeaveType;
import java.time.LocalDate;

@Data
public class LeaveRequest {
    @NotBlank(message = "Applicant is required")
    private String applicant;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    private String reason;

    @NotNull(message = "Leave type is required")
    private LeaveType leaveType;

    private String l1Supervisor;
    private String l2Supervisor;
}
