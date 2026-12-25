param([string]$BackupDirectory = "./backups")
$ErrorActionPreference = "Stop"
foreach ($name in @("DATABASE_URL", "DATABASE_USERNAME", "DATABASE_PASSWORD")) {
    if (-not [Environment]::GetEnvironmentVariable($name)) { throw "Set $name before running this script." }
}
$uri = [Uri]($env:DATABASE_URL -replace '^jdbc:', '')
$dbName = $uri.AbsolutePath.TrimStart('/')
if (-not $dbName) { throw "DATABASE_URL must include a database name." }
New-Item -ItemType Directory -Force -Path $BackupDirectory | Out-Null
$stamp = (Get-Date).ToUniversalTime().ToString("yyyyMMddTHHmmssZ")
$file = Join-Path $BackupDirectory "smartclinic-$stamp.dump"
$env:PGPASSWORD = $env:DATABASE_PASSWORD
try {
    & pg_dump --host $uri.Host --port $(if ($uri.IsDefaultPort) { 5432 } else { $uri.Port }) --username $env:DATABASE_USERNAME --format custom --no-owner --file $file $dbName
    if ($LASTEXITCODE -ne 0) { throw "pg_dump failed with exit code $LASTEXITCODE" }
    $hash = Get-FileHash -Algorithm SHA256 $file
    "$($hash.Hash.ToLower())  $(Split-Path -Leaf $file)" | Set-Content "$file.sha256"
    Write-Host "Backup created: $file"
}
finally { Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue }
