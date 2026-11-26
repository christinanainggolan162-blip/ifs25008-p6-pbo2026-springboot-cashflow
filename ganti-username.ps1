# Mengganti placeholder "ifs18000" dengan username Anda di seluruh proyek.
# Pemakaian (PowerShell, dari folder proyek):
#   .\ganti-username.ps1 -Username ifs18xxx
# Setelah selesai, ganti nama FOLDER proyek ini menjadi {username}-p6-pbo2026-springboot-cashflow.
param([Parameter(Mandatory = $true)][string]$Username)

$new = $Username.Trim().ToLower()
if ($new -notmatch '^[a-z][a-z0-9]*$') { throw "Username hanya boleh huruf kecil/angka dan diawali huruf." }
$old = 'ifs18000'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$skip = '\\(target|\.git|node_modules|\.idea|uploads)\\'
$binary = '\.(png|jpg|jpeg|gif|jar|class)$'

Get-ChildItem -Path $root -Recurse -File -Force |
    Where-Object { $_.FullName -notmatch $skip -and $_.Name -ne 'ganti-username.ps1' -and $_.Name -notmatch $binary } |
    ForEach-Object {
        $text = [System.IO.File]::ReadAllText($_.FullName)
        if ($text.Contains($old)) {
            [System.IO.File]::WriteAllText($_.FullName, $text.Replace($old, $new), (New-Object System.Text.UTF8Encoding($false)))
        }
    }

foreach ($area in 'main', 'test') {
    $dir = Join-Path $root "src\$area\java\org\delcom\${old}springbootcashflow"
    if (Test-Path $dir) { Rename-Item -Path $dir -NewName "${new}springbootcashflow" }
}
Write-Host "Selesai. Package: org.delcom.${new}springbootcashflow"
Write-Host "Langkah terakhir: ganti nama folder proyek menjadi ${new}-p6-pbo2026-springboot-cashflow"
