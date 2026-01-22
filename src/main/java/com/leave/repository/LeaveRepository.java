package com.leave.repository;

import com.leave.model.Leave;
import com.leave.model.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDate;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {
    List<Leave> findByApplicant(String applicant);
    List<Leave> findByStatus(LeaveStatus status);
    List<Leave> findByL1SupervisorAndStatus(String l1Supervisor, LeaveStatus status);
    List<Leave> findByL2SupervisorAndStatus(String l2Supervisor, LeaveStatus status);
    List<Leave> findByApplicantAndStartDateGreaterThanEqualAndEndDateLessThanEqual(String applicant, LocalDate startDate, LocalDate endDate);
}
