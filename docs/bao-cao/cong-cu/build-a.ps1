# Lam moi anh minh chung trong docs/bao-cao/hinh/ tu thu muc chup man hinh demo.
# LUU Y: BAO_CAO_CHINH.md va BAO_CAO_TONG_HOP.md la nguon viet tay, script nay
# KHONG sinh lai markdown - chi chep de anh PNG vao hinh/.
param(
    [string]$DemoDir = "$env:USERPROFILE\Downloads\555Rental-demo"
)
$ErrorActionPreference = 'Stop'
$hinh = Join-Path $PSScriptRoot '..\hinh'
$hinh = [IO.Path]::GetFullPath($hinh)

if (-not (Test-Path -LiteralPath $DemoDir)) {
    Write-Host "Khong thay thu muc anh demo: $DemoDir" -ForegroundColor Yellow
    Write-Host "Truyen duong dan khac bang tham so -DemoDir." -ForegroundColor Yellow
} else {
    $map = [ordered]@{
        '01-admin-login.png'             = 'admin-dang-nhap.png'
        '02-admin-home.png'              = 'admin-tong-quan.png'
        '03-admin-khu-tro.png'           = 'admin-khu-tro.png'
        '04-admin-phong.png'             = 'admin-phong.png'
        '05-admin-hoa-don.png'           = 'admin-hoa-don.png'
        '06-admin-thanh-toan.png'        = 'admin-thanh-toan.png'
        '07-admin-su-co.png'             = 'admin-su-co.png'
        '08-admin-bao-cao.png'           = 'admin-bao-cao.png'
        '09-admin-drawer.png'            = 'admin-drawer.png'
        '09-admin-ghi-chi-so.png'        = 'admin-ghi-chi-so.png'
        '10-admin-dialog-ghi-chi-so.png' = 'admin-dialog-ghi-chi-so.png'
        '12-admin-quanly-drawer.png'     = 'admin-drawer-quanly.png'
        '10-client-home.png'             = 'client-trang-chu.png'
        '11-client-tim-phong.png'        = 'client-tim-phong.png'
        '12-client-hoa-don.png'          = 'client-hoa-don.png'
        '13-client-su-co.png'            = 'client-su-co.png'
        '14-client-tai-khoan.png'        = 'client-tai-khoan.png'
    }
    foreach ($k in $map.Keys) {
        $src = Join-Path $DemoDir $k
        if (Test-Path -LiteralPath $src) {
            Copy-Item -LiteralPath $src -Destination (Join-Path $hinh $map[$k]) -Force
        } else {
            Write-Host "  thieu anh: $k" -ForegroundColor Yellow
        }
    }
}

$can = @(
    'so-do-use-case.png', 'so-do-erd.png', 'so-do-kien-truc.png',
    'admin-dang-nhap.png', 'admin-tong-quan.png', 'admin-khu-tro.png',
    'admin-phong.png', 'admin-ghi-chi-so.png', 'admin-dialog-ghi-chi-so.png',
    'admin-hoa-don.png', 'admin-thanh-toan.png', 'admin-su-co.png',
    'admin-bao-cao.png', 'admin-bao-cao-cong-no.png', 'admin-drawer.png', 'admin-drawer-quanly.png',
    'client-trang-chu.png', 'client-tim-phong.png', 'client-hoa-don.png',
    'client-su-co.png', 'client-tai-khoan.png'
)
$thieu = @()
foreach ($f in $can) { if (-not (Test-Path -LiteralPath (Join-Path $hinh $f))) { $thieu += $f } }
Write-Host ("Anh trong hinh/: {0}/{1}" -f ($can.Count - $thieu.Count), $can.Count)
if ($thieu.Count -gt 0) { Write-Host ("  con thieu: " + ($thieu -join ', ')) -ForegroundColor Yellow }

Write-Host "Buoc tiep theo: .\build-d.ps1 (ban chinh) hoac build-d.ps1 voi -Md BAO_CAO_TONG_HOP.md (phu luc)."
