param([Parameter(Mandatory=$true)][string]$BackupFile)
$ErrorActionPreference = "Stop"
foreach ($name in @("DATABASE_URL", "DATABASE_USERNAME", "DATABASE_PASSWORD")) {
    if (-not [Environment]::GetEnvironmentVariable($name)) { throw "Set $name before running this script." }
}
if (-not (Test-Path -LiteralPath $BackupFile -PathType Leaf)) { throw "Backup file not found." }
Write-Warning "Restore can overwrite database objects in the target database."
$confirmation = Read-Host "Type RESTORE to continue"
if ($confirmation -cne "RESTORE") { Write-Host "Restore cancelled"; exit 0 }
$uri = [Uri]($env:DATABASE_URL -replace '^jdbc:', '')
$dbName = $uri.AbsolutePath.TrimStart('/')
$port = if ($uri.IsDefaultPort) { 5432 } else { $uri.Port }
$env:PGPASSWORD = $env:DATABASE_PASSWORD
try {
    & pg_restore --clean --if-exists --no-owner --host $uri.Host --port $port --username $env:DATABASE_USERNAME --dbname $dbName $BackupFile
    if ($LASTEXITCODE -ne 0) { throw "pg_restore failed with exit code $LASTEXITCODE" }
    Write-Host "Restore completed. Verify application health and data integrity before reopening traffic."
}
finally { Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue }
