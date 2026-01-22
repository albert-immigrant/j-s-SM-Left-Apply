# Leave Apply Application

A Spring Boot application for managing leave applications with a state machine workflow and two-level supervisor audit system.

## Features

- **Leave Application**: Users can apply for leave with start date, end date, and reason
- **Leave Cancellation**: Users can cancel their leave applications (before approval/rejection)
- **Two-Level Audit System**: 
  - L1 Supervisor: First level approval
  - L2 Supervisor: Second level approval
- **State Machine**: Uses Spring State Machine to manage leave workflow states
- **MySQL Database**: Persistent storage for leaves, users, and audit records

## Technology Stack

### Backend
- Spring Boot 3.2.0
- Spring State Machine 4.0.0
- Spring Security with JWT
- Spring Data JPA
- MySQL
- Lombok

### Frontend
- React 18.2.0
- React Router DOM
- Axios for API calls
- JWT Authentication

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+ and npm (for frontend)

## Database Setup

1. Create a MySQL database:
```sql
CREATE DATABASE leave_db;
```

2. Update `application.properties` with your MySQL credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/leave_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## Running the Application

### Backend Setup

1. Build the project:
```bash
mvn clean install
```

2. Run the Spring Boot application:
```bash
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### Frontend Setup

1. Navigate to the frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the React development server:
```bash
npm start
```

The frontend will start on `http://localhost:3000`

### Authentication

The application uses JWT (JSON Web Tokens) for authentication:

1. **Register a new user** at `/register`
   - Choose role: USER, L1 (L1 Supervisor), or L2 (L2 Supervisor)
   
2. **Login** at `/login`
   - After successful login, you'll receive a JWT token
   - The token is stored in localStorage and automatically included in API requests

3. **Access protected routes**
   - All leave management endpoints require authentication
   - The JWT token is validated on each request

### Default User Roles

- **USER**: Can apply for leave and view their own leaves
- **L1**: L1 Supervisor - Can audit leaves at first level
- **L2**: L2 Supervisor - Can audit leaves at second level

### Test Accounts

The application automatically creates test accounts on startup:

#### Core Test Accounts
| Username | Password | Role | Purpose |
|----------|----------|------|---------|
| `testuser` | `password123` | USER | Normal employee who can apply for leave |
| `supervisor` | `password123` | L1 Supervisor | First level approval |
| `manager` | `password123` | L2 Supervisor | Second level approval |

#### Additional Demo Users
| Username | Password | Role | Supervisors |
|----------|----------|------|-------------|
| `john.doe` | `demo123` | USER | L1: supervisor, L2: manager |
| `jane.smith` | `demo123` | USER | L1: supervisor, L2: manager |
| `bob.wilson` | `demo123` | USER | L1: supervisor, L2: manager |

**Quick Test Flow:**
1. Login as `john.doe` / `demo123` and apply for leave
2. Login as `supervisor` / `password123` to approve at L1 level
3. Login as `manager` / `password123` to approve at L2 level
4. Login as `john.doe` to see approved leave

## Frontend Features

- **Login/Register**: User authentication with JWT
- **Dashboard**: Overview of leave statistics
- **Leave Management**: Apply for leave, view leave history
- **Audit Interface**: Supervisors can review and approve/reject leaves
- **Responsive Design**: Modern UI with clean design

## API Endpoints

### Authentication

#### Register
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "john.doe",
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "role": "USER",
  "supervisorL1": "manager1",
  "supervisorL2": "director1"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "john.doe",
  "password": "password123"
}
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john.doe",
  "role": "USER",
  "name": "John Doe"
}
```

#### Register Tenant
```http
POST /api/auth/tenant
Content-Type: application/json

{
  "tenantId": "coA",
  "displayName": "Company A"
}
```

Includes a new tenant record under the `default` tenant context; supply `X-Tenant-ID` on later requests so the application uses the prefixed tables (`tb_<tenant>_*`).

**Note**: Include the token in subsequent requests:
```
Authorization: Bearer <token>
```

### Leave Management

#### Apply for Leave
```http
POST /api/leaves
Content-Type: application/json

{
  "applicant": "john.doe",
  "startDate": "2024-01-15",
  "endDate": "2024-01-20",
  "reason": "Vacation",
  "l1Supervisor": "manager1",
  "l2Supervisor": "director1"
}
```

### Cancel Leave
```http
POST /api/leaves/{id}/cancel?applicant=john.doe
```

### L1 Supervisor Audit
```http
POST /api/leaves/{id}/audit/l1
Content-Type: application/json

{
  "auditor": "manager1",
  "action": "pass",  // or "reject" or "return"
  "comment": "Approved"
}
```

### L2 Supervisor Audit
```http
POST /api/leaves/{id}/audit/l2
Content-Type: application/json

{
  "auditor": "director1",
  "action": "pass",  // or "reject" or "return"
  "comment": "Final approval"
}
```

### Resubmit Leave (after return)
```http
PUT /api/leaves/{id}/resubmit
Content-Type: application/json

{
  "applicant": "john.doe",
  "startDate": "2024-01-15",
  "endDate": "2024-01-20",
  "reason": "Updated reason",
  "l1Supervisor": "manager1",
  "l2Supervisor": "director1"
}
```

### Get Leave by ID
```http
GET /api/leaves/{id}
```

### Get Leaves by Applicant
```http
GET /api/leaves/applicant/{applicant}
```

### Get Leaves for L1 Supervisor
```http
GET /api/leaves/l1/{supervisor}
```

### Get Leaves for L2 Supervisor
```http
GET /api/leaves/l2/{supervisor}
```

## State Machine Flow

The leave application follows this state machine flow:

1. **APPLIED** → User submits application → **L1_PENDING**
2. **L1_PENDING** → L1 supervisor actions:
   - Pass → **L2_PENDING**
   - Reject → **REJECTED** (end state)
   - Return → **RETURNED_TO_USER**
3. **RETURNED_TO_USER** → User resubmits → **L1_PENDING**
4. **L2_PENDING** → L2 supervisor actions:
   - Pass → **APPROVED** (end state)
   - Reject → **REJECTED** (end state)
   - Return → **RETURNED_TO_L1**
5. **RETURNED_TO_L1** → L1 resubmits → **L2_PENDING**
6. **CANCELLED** → Can be cancelled from APPLIED or L1_PENDING states

## Example Workflow

1. User applies for leave → Status: L1_PENDING
2. L1 supervisor reviews and passes → Status: L2_PENDING
3. L2 supervisor reviews and passes → Status: APPROVED

Or:

1. User applies for leave → Status: L1_PENDING
2. L1 supervisor returns for modification → Status: RETURNED_TO_USER
3. User resubmits → Status: L1_PENDING
4. L1 supervisor passes → Status: L2_PENDING
5. L2 supervisor passes → Status: APPROVED

## Database Schema

The application creates the following tables:
- `leaves`: Stores leave applications
- `audit_records`: Stores audit history
- `users`: Stores user information (optional, for future use)

## Project Structure

```
├── src/main/java/com/leave/
│   ├── config/          # Configuration (State Machine, Security)
│   ├── controller/      # REST Controllers
│   ├── dto/            # Data Transfer Objects
│   ├── model/          # Entity Models
│   ├── repository/     # JPA Repositories
│   ├── security/       # JWT and Security Configuration
│   └── service/        # Business Logic
├── frontend/
│   ├── src/
│   │   ├── components/ # React Components
│   │   ├── context/    # React Context (Auth)
│   │   └── services/   # API Services
│   └── public/         # Static Files
└── README.md
```

## Configuration

### JWT Configuration

JWT settings can be configured in `application.properties`:

```properties
jwt.secret=your-secret-key-must-be-at-least-256-bits-long
jwt.expiration=86400000  # 24 hours in milliseconds
```

### CORS Configuration

The backend is configured to accept requests from `http://localhost:3000` (React dev server).

### Multi-Tenant Behavior

- Every JPA entity now uses tenant-prefixed tables named `tb_<tenant>_<entity>`, where the current tenant ID is read from the `X-Tenant-ID` request header.
- If no tenant header is supplied the `default` tenant is assumed, so requests still work against `tb_default_*` tables.
- Registering a tenant creates copies of the default tables (`tb_<tenant>_leaves`, `tb_<tenant>_users`, `tb_<tenant>_leave_types`, `tb_<tenant>_audit_records`) immediately after the tenant record is saved, so you can start calling the new schema without waiting for Hibernate’s auto-update.

## Notes

- The state machine uses in-memory persistence for simplicity
- For production, consider using Redis or database-based state machine persistence
- All dates should be in ISO format (YYYY-MM-DD)
- Action values for audit: "pass", "reject", "return"
- JWT tokens expire after 24 hours (configurable)
- Passwords are encrypted using BCrypt
