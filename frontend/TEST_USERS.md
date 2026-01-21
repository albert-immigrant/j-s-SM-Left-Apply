# Test User Accounts

The application automatically creates test accounts on startup for easy testing.

## Test Accounts

### 1. Normal User
- **Username**: `testuser`
- **Password**: `password123`
- **Role**: USER
- **Capabilities**: 
  - Apply for leave
  - View own leaves
  - Cancel pending leaves
  - Resubmit returned leaves

### 2. L1 Supervisor
- **Username**: `supervisor`
- **Password**: `password123`
- **Role**: L1 Supervisor
- **Capabilities**:
  - Review leave applications
  - Approve/Reject/Return leaves at L1 level
  - All USER capabilities

### 3. L2 Manager
- **Username**: `manager`
- **Password**: `password123`
- **Role**: L2 Supervisor
- **Capabilities**:
  - Review leave applications
  - Approve/Reject/Return leaves at L2 level
  - All USER capabilities

## Demo User Accounts

Additional realistic demo users for testing:

### 4. John Doe
- **Username**: `john.doe`
- **Password**: `demo123`
- **Role**: USER
- **Supervisors**: L1: supervisor, L2: manager

### 5. Jane Smith
- **Username**: `jane.smith`
- **Password**: `demo123`
- **Role**: USER
- **Supervisors**: L1: supervisor, L2: manager

### 6. Bob Wilson
- **Username**: `bob.wilson`
- **Password**: `demo123`
- **Role**: USER
- **Supervisors**: L1: supervisor, L2: manager

## Testing Workflow

### Complete Approval Flow:
1. Login as **testuser**
2. Apply for leave (set L1 supervisor: `supervisor`, L2 supervisor: `manager`)
3. Logout
4. Login as **supervisor**
5. Go to Audit page and approve the leave
6. Logout
7. Login as **manager**
8. Go to Audit page and approve the leave
9. Login as **testuser** to see approved leave

### Return Flow:
1. Login as **testuser**
2. Apply for leave
3. Login as **supervisor**
4. Return the leave (select "Return" action)
5. Login as **testuser**
6. Modify and resubmit the leave

## Notes
- These accounts are created automatically when the backend starts
- Password is the same for all: `password123`
- You can still register new users through the registration page
