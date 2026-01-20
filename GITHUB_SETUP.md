# GitHub Setup Instructions

## Step 1: Create a GitHub Repository

1. Go to https://github.com/new
2. Repository name: `leave-apply-app` (or your preferred name)
3. Description: "Leave application with Spring State Machine and MySQL"
4. Choose Public or Private
5. **DO NOT** initialize with README, .gitignore, or license (we already have these)
6. Click "Create repository"

## Step 2: Add Remote and Push

After creating the repository, GitHub will show you commands. Use these:

```bash
# Add the remote (replace YOUR_USERNAME with your GitHub username)
git remote add origin https://github.com/YOUR_USERNAME/leave-apply-app.git

# Push to GitHub
git branch -M main
git push -u origin main
```

Or if you prefer SSH:
```bash
git remote add origin git@github.com:YOUR_USERNAME/leave-apply-app.git
git branch -M main
git push -u origin main
```

## Quick Command (after creating repo)

Once you have your repository URL, run:
```bash
git remote add origin <YOUR_REPO_URL>
git branch -M main
git push -u origin main
```
