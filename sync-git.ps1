param(
    [string]$Message = "Auto-sync project updates"
)

$ErrorActionPreference = "Continue"
Write-Host "=== Starting GitHub Sync ===" -ForegroundColor Cyan

# 1. Ensure .gitignore protects locked browser profiles and logs
$ignoreRules = @(
    "data/server/browser_profile_*/",
    "logs/",
    "configs/trusted_tokens.json",
    "configs/client_settings.json"
)
if (-not (Test-Path ".gitignore")) { New-Item ".gitignore" -ItemType File | Out-Null }
$currentIgnore = Get-Content ".gitignore" -Raw
foreach ($rule in $ignoreRules) {
    if ($currentIgnore -notmatch [regex]::Escape($rule)) {
        Add-Content ".gitignore" "`n$rule"
    }
}

# 2. Untrack browser profiles if already cached
git rm -r --cached --ignore-unmatch data/server/browser_profile_chrome 2>$null | Out-Null
git rm -r --cached --ignore-unmatch data/server/browser_profile_edge 2>$null | Out-Null
git rm -r --cached --ignore-unmatch data/server/browser_profile_firefox 2>$null | Out-Null

# 3. Stage and commit local changes
git add -A
$status = git status --porcelain
if ($status) {
    Write-Host "Committing changes: $Message" -ForegroundColor Yellow
    git commit -m "$Message"
} else {
    Write-Host "Nothing new to commit locally." -ForegroundColor DarkGray
}

# 4. Pull remote changes with rebase
Write-Host "Pulling from origin/main..." -ForegroundColor Cyan
git pull --rebase origin main

# Auto-resolve bundle conflicts in favor of local files
if ($LASTEXITCODE -ne 0) {
    Write-Host "Merge conflict detected, keeping local BUNDLE files..." -ForegroundColor Yellow
    git checkout --ours BUNDLE_BACKEND.md BUNDLE_FRONTEND.md 2>$null
    git add BUNDLE_BACKEND.md BUNDLE_FRONTEND.md 2>$null
    git rebase --continue
}

# 5. Push to GitHub
Write-Host "Pushing to GitHub..." -ForegroundColor Green
git push origin main

if ($LASTEXITCODE -eq 0) {
    Write-Host "=== SYNC SUCCESSFUL ===" -ForegroundColor Green
} else {
    Write-Host "=== PUSH FAILED: Check output above ===" -ForegroundColor Red
}
