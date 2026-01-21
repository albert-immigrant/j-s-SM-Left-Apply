# PowerShell script to create demo users through backend API
# Make sure the backend is running on http://localhost:8080 before running this script

$baseUrl = "http://localhost:8090/api/auth/register"

Write-Host "======================================" -ForegroundColor Cyan
Write-Host "Creating Demo Users via Backend API" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

# Demo User 1: John Doe
Write-Host "Creating user: john.doe..." -ForegroundColor Yellow
$johnDoe = @{
    username = "john.doe"
    name = "John Doe"
    email = "john.doe@company.com"
    password = "demo123"
    role = "USER"
    supervisorL1 = "supervisor"
    supervisorL2 = "manager"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri $baseUrl -Method Post -Body $johnDoe -ContentType "application/json"
    Write-Host "✓ Created: john.doe" -ForegroundColor Green
    Write-Host "  Token: $($response.token.Substring(0, 20))..." -ForegroundColor Gray
} catch {
    Write-Host "✗ Failed to create john.doe: $($_.Exception.Message)" -ForegroundColor Red
}

Start-Sleep -Milliseconds 500

# Demo User 2: Jane Smith
Write-Host "Creating user: jane.smith..." -ForegroundColor Yellow
$janeSmith = @{
    username = "jane.smith"
    name = "Jane Smith"
    email = "jane.smith@company.com"
    password = "demo123"
    role = "USER"
    supervisorL1 = "supervisor"
    supervisorL2 = "manager"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri $baseUrl -Method Post -Body $janeSmith -ContentType "application/json"
    Write-Host "✓ Created: jane.smith" -ForegroundColor Green
    Write-Host "  Token: $($response.token.Substring(0, 20))..." -ForegroundColor Gray
} catch {
    Write-Host "✗ Failed to create jane.smith: $($_.Exception.Message)" -ForegroundColor Red
}

Start-Sleep -Milliseconds 500

# Demo User 3: Bob Wilson
Write-Host "Creating user: bob.wilson..." -ForegroundColor Yellow
$bobWilson = @{
    username = "bob.wilson"
    name = "Bob Wilson"
    email = "bob.wilson@company.com"
    password = "demo123"
    role = "USER"
    supervisorL1 = "supervisor"
    supervisorL2 = "manager"
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod -Uri $baseUrl -Method Post -Body $bobWilson -ContentType "application/json"
    Write-Host "✓ Created: bob.wilson" -ForegroundColor Green
    Write-Host "  Token: $($response.token.Substring(0, 20))..." -ForegroundColor Gray
} catch {
    Write-Host "✗ Failed to create bob.wilson: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "======================================" -ForegroundColor Cyan
Write-Host "Demo Users Created Successfully!" -ForegroundColor Green
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Login credentials:" -ForegroundColor White
Write-Host "1. john.doe / demo123" -ForegroundColor White
Write-Host "2. jane.smith / demo123" -ForegroundColor White
Write-Host "3. bob.wilson / demo123" -ForegroundColor White
Write-Host ""
Write-Host "Frontend: http://localhost:3000" -ForegroundColor Cyan
