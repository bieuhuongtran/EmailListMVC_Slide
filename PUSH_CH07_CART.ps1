# Create an independent ch07-cart branch in the existing EmailListMVC_Slide repo.
# Requires Git for Windows and write access as GitHub user bieuhuongtran.
$ErrorActionPreference = 'Stop'

$repo = 'https://github.com/bieuhuongtran/EmailListMVC_Slide.git'
$branch = 'ch07-cart'
$source = Split-Path -Parent $MyInvocation.MyCommand.Path

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    throw 'Git not found. Install Git for Windows and open a new PowerShell window.'
}
if (-not (Test-Path -LiteralPath (Join-Path $source 'pom.xml'))) {
    throw 'pom.xml not found. Extract the complete Ch07Cart_Servlet_API.zip first.'
}

$work = Join-Path $env:TEMP ('ch07cart_push_' + [guid]::NewGuid().ToString('N'))
Write-Host "Cloning the original repository to $work"
git clone $repo $work
if ($LASTEXITCODE -ne 0) { throw 'git clone failed.' }

$existing = git -C $work ls-remote --heads origin $branch
if ($LASTEXITCODE -ne 0) { throw 'Could not check remote branch.' }
if ($existing) {
    throw 'The ch07-cart branch already exists. Stopping to avoid overwriting existing work.'
}

# New branch does not change or push to main.
git -C $work switch --orphan $branch
if ($LASTEXITCODE -ne 0) { throw 'Cannot create new branch.' }

# Only remove files inside the new, temporary clone, never the user's original repo.
Get-ChildItem -LiteralPath $work -Force | Where-Object { $_.Name -ne '.git' } |
    Remove-Item -Recurse -Force

Get-ChildItem -LiteralPath $source -Force |
    Where-Object { $_.Name -notin @('target', '.git', 'ch07cart.war') } |
    Copy-Item -Destination $work -Recurse -Force

git -C $work add -A
if ($LASTEXITCODE -ne 0) { throw 'git add failed.' }
git -C $work commit -m 'Add Chapter 7 CD shopping cart servlet app'
if ($LASTEXITCODE -ne 0) {
    throw 'git commit failed. Configure git user.name and user.email, then run the script again.'
}

git -C $work push -u origin $branch
if ($LASTEXITCODE -ne 0) {
    throw 'Push failed. Sign into GitHub as bieuhuongtran with write access, then retry.'
}

Write-Host ''
Write-Host 'PUSH SUCCESSFUL' -ForegroundColor Green
Write-Host 'GitHub: https://github.com/bieuhuongtran/EmailListMVC_Slide/tree/ch07-cart'
Write-Host 'Next: Render > New > Web Service > select the repo and ch07-cart branch.'
