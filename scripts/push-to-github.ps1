$ErrorActionPreference = "Stop"
$env:Path = [System.Environment]::GetEnvironmentVariable("Path", "Machine") + ";" +
    [System.Environment]::GetEnvironmentVariable("Path", "User")

Set-Location $PSScriptRoot\..

$repoName = "namsoul-clinic-android"

gh auth status 2>&1 | Out-Null
if ($LASTEXITCODE -ne 0) {
    Write-Host "먼저 실행: gh auth login"
    exit 1
}

$hasOrigin = git remote get-url origin 2>$null
if (-not $hasOrigin) {
    gh repo create $repoName --public --source=. --remote=origin --push `
        --description "Namsoul Internal Medicine clinic WebView Android app"
} else {
    git push -u origin main
}

Write-Host "완료."
