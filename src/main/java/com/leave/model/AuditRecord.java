package com.leave.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long leaveId;

    @Column(nullable = false)
    private String auditor;

    @Column(nullable = false)
    private String level; // L1 or L2

    @Column(nullable = false)
    private String action; // pass, reject, return

    @Column(length = 1000)
    private String comment;

    @Column(nullable = false)
    private LocalDateTime auditTime;

    @PrePersist
    protected void onCreate() {
        auditTime = LocalDateTime.now();
    }
}
