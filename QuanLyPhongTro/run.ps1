

$MVN = "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.1.1\plugins\maven\lib\maven3\bin\mvn.cmd"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"

Write-Host "============================================" -ForegroundColor Cyan
Write-Host " Phan Mem Quan Ly Phong Tro" -ForegroundColor Yellow
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Kiểm tra Maven
if (-not (Test-Path $MVN)) {
    Write-Host "Loi: Khong tim thay Maven trong IntelliJ IDEA!" -ForegroundColor Red
    Write-Host "Hay mo project trong IntelliJ IDEA va chay tu do." -ForegroundColor Yellow
    Read-Host "Nhan Enter de thoat"
    exit 1
}

Write-Host "Maven: $MVN" -ForegroundColor Green
Write-Host "Java: $env:JAVA_HOME" -ForegroundColor Green
Write-Host ""
Write-Host "Dang khoi dong ung dung..." -ForegroundColor Yellow
Write-Host ""

& $MVN javafx:run

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "App da thoat voi loi. Kiem tra console phia tren." -ForegroundColor Red
    Read-Host "Nhan Enter de thoat"
}
