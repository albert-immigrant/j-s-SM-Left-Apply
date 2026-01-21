#!/bin/bash
# Bash script to create demo users through backend API
# Make sure the backend is running on http://localhost:8080 before running this script

BASE_URL="http://localhost:8080/api/auth/register"

echo "======================================"
echo "Creating Demo Users via Backend API"
echo "======================================"
echo ""

# Demo User 1: John Doe
echo "Creating user: john.doe..."
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john.doe",
    "name": "John Doe",
    "email": "john.doe@company.com",
    "password": "demo123",
    "role": "USER",
    "supervisorL1": "supervisor",
    "supervisorL2": "manager"
  }' \
  -s | jq -r '"✓ Created: john.doe - Token: " + .token[:20] + "..."' || echo "✗ Failed to create john.doe"

sleep 0.5

# Demo User 2: Jane Smith
echo "Creating user: jane.smith..."
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "jane.smith",
    "name": "Jane Smith",
    "email": "jane.smith@company.com",
    "password": "demo123",
    "role": "USER",
    "supervisorL1": "supervisor",
    "supervisorL2": "manager"
  }' \
  -s | jq -r '"✓ Created: jane.smith - Token: " + .token[:20] + "..."' || echo "✗ Failed to create jane.smith"

sleep 0.5

# Demo User 3: Bob Wilson
echo "Creating user: bob.wilson..."
curl -X POST "$BASE_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "bob.wilson",
    "name": "Bob Wilson",
    "email": "bob.wilson@company.com",
    "password": "demo123",
    "role": "USER",
    "supervisorL1": "supervisor",
    "supervisorL2": "manager"
  }' \
  -s | jq -r '"✓ Created: bob.wilson - Token: " + .token[:20] + "..."' || echo "✗ Failed to create bob.wilson"

echo ""
echo "======================================"
echo "Demo Users Created Successfully!"
echo "======================================"
echo ""
echo "Login credentials:"
echo "1. john.doe / demo123"
echo "2. jane.smith / demo123"
echo "3. bob.wilson / demo123"
echo ""
echo "Frontend: http://localhost:3000"
