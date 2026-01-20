package com.leave.repository;

import com.leave.model.AuditRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditRecordRepository extends JpaRepository<AuditRecord, Long> {
    List<AuditRecord> findByLeaveId(Long leaveId);
    List<AuditRecord> findByAuditor(String auditor);
}
