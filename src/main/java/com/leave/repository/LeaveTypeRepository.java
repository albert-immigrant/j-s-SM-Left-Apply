package com.leave.repository;

import com.leave.model.LeaveTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LeaveTypeRepository extends JpaRepository<LeaveTypeEntity, Long> {
    Optional<LeaveTypeEntity> findByCode(String code);
}
