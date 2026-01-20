# PowerShell script to create GitHub repository
$repoName = "j-s-SM-Left-Apply"
$description = "Leave application with Spring State Machine and MySQL"

Write-Host "================================================"
Write-Host "GitHub Repository Setup"
Write-Host "================================================"
Write-Host "Repository Name: $repoName"
Write-Host "Description: $description"
Write-Host ""
Write-Host "Opening GitHub repository creation page..."
Write-Host "After creating the repository, come back here."
Write-Host ""

# Open GitHub new repository page with pre-filled name
$url = "https://github.com/new?name=$repoName&description=$([System.Web.HttpUtility]::UrlEncode($description))"
Start-Process $url

Write-Host ""
Write-Host "After creating the repository on GitHub, press any key to continue..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")

Write-Host ""
Write-Host "Please enter your GitHub username:"
$username = Read-Host

Write-Host ""
Write-Host "Adding remote and pushing to GitHub..."
git remote add origin "https://github.com/$username/$repoName.git"
git branch -M main
git push -u origin main

Write-Host ""
Write-Host "Done! Your repository is now on GitHub:"
Write-Host "https://github.com/$username/$repoName"
