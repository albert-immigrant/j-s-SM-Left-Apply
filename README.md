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

- Spring Boot 3.2.0
- Spring State Machine 4.0.0
- Spring Data JPA
- MySQL
- Lombok

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+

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

1. Build the project:
```bash
mvn clean install
```

2. Run the application:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Apply for Leave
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

## Notes

- The state machine uses in-memory persistence for simplicity
- For production, consider using Redis or database-based state machine persistence
- All dates should be in ISO format (YYYY-MM-DD)
- Action values for audit: "pass", "reject", "return"
