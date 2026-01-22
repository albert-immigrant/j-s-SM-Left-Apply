package com.leave.service;

import com.leave.dto.AuditRequest;
import com.leave.dto.LeaveRequest;
import com.leave.dto.LeaveResponse;
import com.leave.model.AuditRecord;
import com.leave.model.Leave;
import com.leave.model.LeaveStatus;
import com.leave.repository.AuditRecordRepository;
import com.leave.repository.LeaveRepository;
import com.leave.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.persist.StateMachinePersister;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final AuditRecordRepository auditRecordRepository;
    private final UserRepository userRepository;
    private final StateMachineService stateMachineService;
    private final StateMachinePersister<LeaveStatus, String, String> stateMachinePersister;

    @Transactional
    public LeaveResponse applyLeave(LeaveRequest request) {
        // Calculate days
        long days = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;

        Leave leave = new Leave();
        leave.setApplicant(request.getApplicant());
        leave.setStartDate(request.getStartDate());
        leave.setEndDate(request.getEndDate());
        leave.setDays((int) days);
        leave.setReason(request.getReason());
        leave.setLeaveType(request.getLeaveType());
        leave.setLeaveType(request.getLeaveType());
        leave.setStatus(LeaveStatus.APPLIED);
        leave.setL1Supervisor(request.getL1Supervisor());
        leave.setL2Supervisor(request.getL2Supervisor());

        leave = leaveRepository.save(leave);

        // Initialize state machine and submit
        StateMachine<LeaveStatus, String> stateMachine;
        try {
            stateMachine = stateMachineService.createStateMachine();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create state machine", e);
        }
        stateMachine.start();
        stateMachine.sendEvent("SUBMIT");

        // Update leave status based on state machine
        leave.setStatus(stateMachine.getState().getId());
        leave = leaveRepository.save(leave);
        
        // Persist state machine state
        try {
            stateMachinePersister.persist(stateMachine, String.valueOf(leave.getId()));
        } catch (Exception e) {
            log.error("Failed to persist state machine", e);
        }

        log.info("Leave applied: {}", leave.getId());
        return mapToResponse(leave);
    }

    @Transactional
    public LeaveResponse cancelLeave(Long leaveId, String applicant) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        if (!leave.getApplicant().equals(applicant)) {
            throw new RuntimeException("Only the applicant can cancel the leave");
        }

        if (leave.getStatus() == LeaveStatus.APPROVED || leave.getStatus() == LeaveStatus.REJECTED 
                || leave.getStatus() == LeaveStatus.CANCELLED) {
            throw new RuntimeException("Cannot cancel leave in current status: " + leave.getStatus());
        }

        StateMachine<LeaveStatus, String> stateMachine;
        try {
            stateMachine = stateMachineService.createStateMachineWithState(leave.getStatus());
        } catch (Exception e) {
            throw new RuntimeException("Failed to create state machine", e);
        }
        stateMachine.start();
        
        stateMachine.sendEvent("CANCEL");
        leave.setStatus(stateMachine.getState().getId());
        leave = leaveRepository.save(leave);
        
        // Persist state machine state
        try {
            stateMachinePersister.persist(stateMachine, String.valueOf(leaveId));
        } catch (Exception e) {
            log.error("Failed to persist state machine", e);
        }

        log.info("Leave cancelled: {}", leaveId);
        return mapToResponse(leave);
    }

    @Transactional
    public LeaveResponse auditLeave(Long leaveId, AuditRequest request, String level) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        // Validate level and status
        if ("L1".equals(level)) {
            if (leave.getStatus() != LeaveStatus.L1_PENDING && leave.getStatus() != LeaveStatus.RETURNED_TO_L1) {
                throw new RuntimeException("Leave is not in L1 pending status");
            }
            if (!leave.getL1Supervisor().equals(request.getAuditor())) {
                throw new RuntimeException("Only assigned L1 supervisor can audit");
            }
        } else if ("L2".equals(level)) {
            if (leave.getStatus() != LeaveStatus.L2_PENDING) {
                throw new RuntimeException("Leave is not in L2 pending status");
            }
            if (!leave.getL2Supervisor().equals(request.getAuditor())) {
                throw new RuntimeException("Only assigned L2 supervisor can audit");
            }
        } else {
            throw new RuntimeException("Invalid audit level: " + level);
        }

        StateMachine<LeaveStatus, String> stateMachine;
        try {
            stateMachine = stateMachineService.createStateMachineWithState(leave.getStatus());
        } catch (Exception e) {
            throw new RuntimeException("Failed to create state machine", e);
        }
        stateMachine.start();
        
        String event = level + "_" + request.getAction().toUpperCase();
        stateMachine.sendEvent(event);

        LeaveStatus newStatus = stateMachine.getState().getId();
        leave.setStatus(newStatus);

        // Save comments
        if ("L1".equals(level)) {
            leave.setL1Comment(request.getComment());
        } else {
            leave.setL2Comment(request.getComment());
        }

        leave = leaveRepository.save(leave);

        // Create audit record
        AuditRecord auditRecord = new AuditRecord();
        auditRecord.setLeaveId(leaveId);
        auditRecord.setAuditor(request.getAuditor());
        auditRecord.setLevel(level);
        auditRecord.setAction(request.getAction());
        auditRecord.setComment(request.getComment());
        auditRecordRepository.save(auditRecord);

        // Save state machine state
        try {
            stateMachinePersister.persist(stateMachine, String.valueOf(leaveId));
        } catch (Exception e) {
            log.error("Failed to persist state machine", e);
        }

        log.info("Leave audited: {} by {} at level {}", leaveId, request.getAuditor(), level);
        return mapToResponse(leave);
    }

    @Transactional
    public LeaveResponse resubmitLeave(Long leaveId, LeaveRequest request) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        if (leave.getStatus() != LeaveStatus.RETURNED_TO_USER) {
            throw new RuntimeException("Leave is not in returned status");
        }

        // Update leave details
        long days = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
        leave.setStartDate(request.getStartDate());
        leave.setEndDate(request.getEndDate());
        leave.setDays((int) days);
        leave.setReason(request.getReason());

        StateMachine<LeaveStatus, String> stateMachine;
        try {
            stateMachine = stateMachineService.createStateMachineWithState(leave.getStatus());
        } catch (Exception e) {
            throw new RuntimeException("Failed to create state machine", e);
        }
        stateMachine.start();
        
        stateMachine.sendEvent("RESUBMIT");
        leave.setStatus(stateMachine.getState().getId());
        leave = leaveRepository.save(leave);
        
        // Persist state machine state
        try {
            stateMachinePersister.persist(stateMachine, String.valueOf(leaveId));
        } catch (Exception e) {
            log.error("Failed to persist state machine", e);
        }

        log.info("Leave resubmitted: {}", leaveId);
        return mapToResponse(leave);
    }

    public List<LeaveResponse> getLeavesByApplicant(String applicant) {
        return leaveRepository.findByApplicant(applicant).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<LeaveResponse> getLeavesByApplicantInRange(String applicant, LocalDate startDate, LocalDate endDate) {
        return leaveRepository
                .findByApplicantAndStartDateGreaterThanEqualAndEndDateLessThanEqual(applicant, startDate, endDate)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<LeaveResponse> getLeavesForL1Supervisor(String supervisor) {
        return leaveRepository.findByL1SupervisorAndStatus(supervisor, LeaveStatus.L1_PENDING).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<LeaveResponse> getLeavesForL2Supervisor(String supervisor) {
        return leaveRepository.findByL2SupervisorAndStatus(supervisor, LeaveStatus.L2_PENDING).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public LeaveResponse getLeaveById(Long id) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));
        return mapToResponse(leave);
    }

    private LeaveResponse mapToResponse(Leave leave) {
        LeaveResponse response = new LeaveResponse();
        response.setId(leave.getId());
        response.setApplicant(leave.getApplicant());
        response.setStartDate(leave.getStartDate());
        response.setEndDate(leave.getEndDate());
        response.setDays(leave.getDays());
        response.setReason(leave.getReason());
        response.setLeaveType(leave.getLeaveType());
        response.setStatus(leave.getStatus());
        response.setCreatedAt(leave.getCreatedAt());
        response.setUpdatedAt(leave.getUpdatedAt());
        response.setL1Supervisor(leave.getL1Supervisor());
        response.setL2Supervisor(leave.getL2Supervisor());
        response.setL1Comment(leave.getL1Comment());
        response.setL2Comment(leave.getL2Comment());
        return response;
    }
}
