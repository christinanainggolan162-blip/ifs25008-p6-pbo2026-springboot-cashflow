# Membuat database PostgreSQL sesuai .env bila belum ada (aman dijalankan berulang).
# Pemakaian (PowerShell, dari folder proyek):
#   .\setup-database.ps1
# Tabel users & transactions TIDAK dibuat di sini: SchemaInitializer membuatnya saat aplikasi start.
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$envFile = Join-Path $root '.env'
if (-not (Test-Path $envFile)) { throw ".env tidak ditemukan di $root (salin dari .env.example)." }

$cfg = @{}
foreach ($raw in Get-Content $envFile) {
    $line = $raw.Trim()
    if ($line -and -not $line.StartsWith('#') -and $line.Contains('=')) {
        $i = $line.IndexOf('=')
        $cfg[$line.Substring(0, $i).Trim()] = $line.Substring($i + 1).Trim().Trim('"').Trim("'")
    }
}

$dbHost = if ($cfg['DB_HOST']) { $cfg['DB_HOST'] } else { 'localhost' }
$dbPort = if ($cfg['DB_PORT']) { $cfg['DB_PORT'] } else { '5432' }
$dbName = if ($cfg['DB_DATABASE']) { $cfg['DB_DATABASE'] } else { 'pbo2026_cashflow' }
$dbUser = if ($cfg['DB_USERNAME']) { $cfg['DB_USERNAME'] } else { 'postgres' }
$dbPass = $cfg['DB_PASSWORD']
if ($dbName -notmatch '^[A-Za-z0-9_]+$') { throw "DB_DATABASE '$dbName' tidak valid (hanya huruf, angka, underscore)." }

$psql = $null
$cmd = Get-Command psql -ErrorAction SilentlyContinue
if ($cmd) { $psql = $cmd.Source }
if (-not $psql) {
    $found = Get-ChildItem 'C:\Program Files\PostgreSQL\*\bin\psql.exe' -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending | Select-Object -First 1
    if ($found) { $psql = $found.FullName }
}
if (-not $psql) { throw "psql tidak ditemukan. Instal PostgreSQL atau tambahkan folder bin-nya ke PATH." }

$env:PGPASSWORD = $dbPass
$exists = & $psql -h $dbHost -p $dbPort -U $dbUser -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='$dbName'"
if ($LASTEXITCODE -ne 0) { throw "Gagal terhubung ke PostgreSQL di ${dbHost}:${dbPort} sebagai '$dbUser'. Periksa DB_* di .env." }

if ("$exists".Trim() -eq '1') {
    Write-Host "Database '$dbName' sudah ada. Tidak ada yang diubah."
} else {
    & $psql -h $dbHost -p $dbPort -U $dbUser -d postgres -c "CREATE DATABASE `"$dbName`""
    if ($LASTEXITCODE -ne 0) { throw "Gagal membuat database '$dbName'." }
    Write-Host "Database '$dbName' berhasil dibuat."
}
