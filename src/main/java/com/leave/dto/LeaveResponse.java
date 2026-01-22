package com.leave.dto;

import com.leave.model.LeaveStatus;
import com.leave.model.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveResponse {
    private Long id;
    private String applicant;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer days;
    private String reason;
    private LeaveStatus status;
    private LeaveType leaveType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String l1Supervisor;
    private String l2Supervisor;
    private String l1Comment;
    private String l2Comment;
}
