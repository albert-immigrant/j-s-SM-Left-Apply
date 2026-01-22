package com.leave.controller;

import com.leave.dto.AuditRequest;
import com.leave.dto.LeaveRequest;
import com.leave.dto.LeaveResponse;
import com.leave.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping
    public ResponseEntity<LeaveResponse> applyLeave(@Valid @RequestBody LeaveRequest request) {
        LeaveResponse response = leaveService.applyLeave(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<LeaveResponse> cancelLeave(
            @PathVariable Long id,
            @RequestParam String applicant) {
        LeaveResponse response = leaveService.cancelLeave(id, applicant);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/audit/l1")
    public ResponseEntity<LeaveResponse> auditL1(
            @PathVariable Long id,
            @Valid @RequestBody AuditRequest request) {
        LeaveResponse response = leaveService.auditLeave(id, request, "L1");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/audit/l2")
    public ResponseEntity<LeaveResponse> auditL2(
            @PathVariable Long id,
            @Valid @RequestBody AuditRequest request) {
        LeaveResponse response = leaveService.auditLeave(id, request, "L2");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/resubmit")
    public ResponseEntity<LeaveResponse> resubmitLeave(
            @PathVariable Long id,
            @Valid @RequestBody LeaveRequest request) {
        LeaveResponse response = leaveService.resubmitLeave(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeaveResponse> getLeave(@PathVariable Long id) {
        LeaveResponse response = leaveService.getLeaveById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/applicant/{applicant}")
    public ResponseEntity<List<LeaveResponse>> getLeavesByApplicant(@PathVariable String applicant) {
        List<LeaveResponse> responses = leaveService.getLeavesByApplicant(applicant);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/applicant/{applicant}/range")
    public ResponseEntity<List<LeaveResponse>> getLeavesByApplicantInRange(
            @PathVariable String applicant,
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<LeaveResponse> responses = leaveService.getLeavesByApplicantInRange(applicant, startDate, endDate);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/l1/{supervisor}")
    public ResponseEntity<List<LeaveResponse>> getLeavesForL1(@PathVariable String supervisor) {
        List<LeaveResponse> responses = leaveService.getLeavesForL1Supervisor(supervisor);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/l2/{supervisor}")
    public ResponseEntity<List<LeaveResponse>> getLeavesForL2(@PathVariable String supervisor) {
        List<LeaveResponse> responses = leaveService.getLeavesForL2Supervisor(supervisor);
        return ResponseEntity.ok(responses);
    }
}
