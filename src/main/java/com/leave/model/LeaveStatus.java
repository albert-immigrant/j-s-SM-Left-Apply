package com.leave.model;

public enum LeaveStatus {
    APPLIED,           // User has applied
    L1_PENDING,        // Waiting for L1 supervisor approval
    L2_PENDING,        // Waiting for L2 supervisor approval
    APPROVED,          // Approved and written to DB
    REJECTED,          // Rejected by supervisor
    CANCELLED,         // Cancelled by user
    RETURNED_TO_USER,  // Returned to user for modification
    RETURNED_TO_L1     // Returned to L1 from L2
}
