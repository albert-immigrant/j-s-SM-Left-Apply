# Demo User Creation Scripts

This folder contains scripts to create demo users through the backend API.

## Prerequisites

1. **Backend must be running** on `http://localhost:8080`
2. **Test accounts must exist** (created automatically by DataSeeder):
   - `supervisor` / `password123` (L1 Supervisor)
   - `manager` / `password123` (L2 Supervisor)

## Usage

### Windows (PowerShell)

```powershell
.\scripts\create-demo-users.ps1
```

### Linux/Mac (Bash)

```bash
chmod +x scripts/create-demo-users.sh
./scripts/create-demo-users.sh
```

## What It Does

The script creates 3 demo users by making POST requests to `/api/auth/register`:

1. **john.doe** / `demo123`
   - Name: John Doe
   - Email: john.doe@company.com
   - Role: USER

2. **jane.smith** / `demo123`
   - Name: Jane Smith
   - Email: jane.smith@company.com
   - Role: USER

3. **bob.wilson** / `demo123`
   - Name: Bob Wilson
   - Email: bob.wilson@company.com
   - Role: USER

All users have:
- L1 Supervisor: `supervisor`
- L2 Supervisor: `manager`

## Output

The script will show:
- ✓ Success message for each created user
- ✗ Error message if creation fails (e.g., user already exists)
- JWT token preview for each created user

## Notes

- If users already exist, you'll see an error (this is normal)
- The script tests the actual registration flow through the API
- All users are created with proper password encryption
- JWT tokens are returned but only needed if testing API directly

## Troubleshooting

**Error: Connection refused**
- Make sure the backend is running: `mvn spring-boot:run`
- Check if backend is on port 8080

**Error: Username already exists**
- Users are already created (this is fine)
- Delete users from database to recreate, or use different usernames

**Error: supervisor or manager not found**
- Run the backend first to create base test accounts
- Check DataSeeder.java is working
