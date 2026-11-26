# Mengganti username (placeholder) di seluruh proyek: isi file + nama folder package.
# Pemakaian (PowerShell, dari folder proyek):
#   .\ganti-username.ps1 -Username ifs18xxx                          # dari ifs25008 -> ifs18xxx
#   .\ganti-username.ps1 -Username ifs18xxx -OldUsername ifs25008    # eksplisit
# Setelah selesai, ganti nama FOLDER proyek ini menjadi {username}-p6-pbo2026-springboot-cashflow.
param(
    [Parameter(Mandatory = $true)][string]$Username,
    [string]$OldUsername = 'ifs25008'
)

$new = $Username.Trim().ToLower()
$old = $OldUsername.Trim().ToLower()
if ($new -notmatch '^[a-z][a-z0-9]*$') { throw "Username hanya boleh huruf kecil/angka dan diawali huruf." }
if ($new -eq $old) { Write-Host "Username sudah '$new'. Tidak ada yang perlu diganti."; return }

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$skip = '[\\/](target|\.git|node_modules|\.idea|\.vaadin|uploads)[\\/]'
$binary = '\.(png|jpg|jpeg|gif|jar|class)$'
$changed = 0

Get-ChildItem -Path $root -Recurse -File -Force |
    Where-Object { $_.FullName -notmatch $skip -and $_.Name -ne 'ganti-username.ps1' -and $_.Name -notmatch $binary } |
    ForEach-Object {
        $text = [System.IO.File]::ReadAllText($_.FullName)
        if ($text.Contains($old)) {
            [System.IO.File]::WriteAllText($_.FullName, $text.Replace($old, $new), (New-Object System.Text.UTF8Encoding($false)))
            $changed++
        }
    }

foreach ($area in 'main', 'test') {
    $dir = Join-Path $root "src/$area/java/org/delcom/${old}springbootcashflow"
    if (Test-Path $dir) { Rename-Item -Path $dir -NewName "${new}springbootcashflow" }
}

if ($changed -eq 0) {
    throw "Tidak ada file yang berisi '$old'. Periksa nilai -OldUsername (username yang saat ini dipakai proyek)."
}
Write-Host "Selesai. $changed file diperbarui. Package: org.delcom.${new}springbootcashflow"
Write-Host "Langkah terakhir: ganti nama folder proyek menjadi ${new}-p6-pbo2026-springboot-cashflow"
