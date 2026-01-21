# Demo Users Setup Guide

This guide shows how to create demo users through the backend API.

## Quick Start

### Step 1: Start the Backend

```bash
mvn spring-boot:run
```

Wait for the message: `Started LeaveApplication in X seconds`

### Step 2: Run the Demo User Script

**Windows:**
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\create-demo-users.ps1
```

**Linux/Mac:**
```bash
chmod +x scripts/create-demo-users.sh
./scripts/create-demo-users.sh
```

### Step 3: Login to Frontend

Open `http://localhost:3000` and login with:
- `john.doe` / `demo123`
- `jane.smith` / `demo123`
- `bob.wilson` / `demo123`

## What Gets Created

The script creates 3 demo users through the `/api/auth/register` endpoint:

| Username | Password | Name | Email | Role |
|----------|----------|------|-------|------|
| john.doe | demo123 | John Doe | john.doe@company.com | USER |
| jane.smith | demo123 | Jane Smith | jane.smith@company.com | USER |
| bob.wilson | demo123 | Bob Wilson | bob.wilson@company.com | USER |

All users have:
- **L1 Supervisor**: supervisor
- **L2 Supervisor**: manager

## Manual Creation (Alternative)

If you prefer to create users manually through the frontend:

1. Go to `http://localhost:3000/register`
2. Fill in the form:
   - Username: `john.doe`
   - Name: `John Doe`
   - Email: `john.doe@company.com`
   - Password: `demo123`
   - Role: `User`
3. Click Register
4. Repeat for other users

## Testing the Full Workflow

1. **Login as john.doe**
   ```
   Username: john.doe
   Password: demo123
   ```

2. **Apply for leave**
   - Click "Apply for Leave"
   - Set dates (e.g., next week)
   - Reason: "Vacation"
   - L1 Supervisor: `supervisor`
   - L2 Supervisor: `manager`
   - Submit

3. **Login as supervisor**
   ```
   Username: supervisor
   Password: password123
   ```

4. **Approve at L1**
   - Click "Audit" in navigation
   - See john.doe's leave request
   - Select "Approve"
   - Add comment: "Approved for L1"
   - Submit

5. **Login as manager**
   ```
   Username: manager
   Password: password123
   ```

6. **Approve at L2**
   - Click "Audit"
   - See john.doe's leave (after L1 approval)
   - Select "Approve"
   - Add comment: "Final approval"
   - Submit

7. **Login as john.doe**
   - View dashboard
   - See approved leave!

## Script Details

The PowerShell script does the following:

```powershell
# For each user, makes a POST request to:
POST http://localhost:8080/api/auth/register

# With body:
{
  "username": "john.doe",
  "name": "John Doe",
  "email": "john.doe@company.com",
  "password": "demo123",
  "role": "USER",
  "supervisorL1": "supervisor",
  "supervisorL2": "manager"
}
```

## Troubleshooting

### Error: 404 Not Found
**Problem**: Backend is not running

**Solution**: Start the backend first
```bash
mvn spring-boot:run
```

### Error: Username already exists
**Problem**: Users are already created

**Solution**: This is fine! Users are already in the database. You can:
- Login with existing credentials
- Delete users from MySQL to recreate
- Use different usernames

### Error: supervisor not found
**Problem**: Base test accounts not created

**Solution**: 
1. Check `DataSeeder.java` is enabled
2. Restart backend to create base accounts
3. Then run the demo user script

### PowerShell Execution Policy Error
**Problem**: Script blocked by Windows security

**Solution**: Use bypass flag
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\create-demo-users.ps1
```

## Database Verification

To verify users were created, connect to MySQL:

```sql
USE leave_db;
SELECT username, name, email, role FROM users;
```

You should see:
- testuser
- supervisor
- manager
- john.doe
- jane.smith
- bob.wilson

## Notes

- Demo users are created via **actual API calls** (not database seeding)
- This tests the complete registration flow
- Passwords are properly encrypted with BCrypt
- JWT tokens are returned but stored in localStorage on login
- Users can immediately login after creation
