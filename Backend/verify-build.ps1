Write-Host "?? Verifying Mohammad Ali Store Project..." -ForegroundColor Cyan
Write-Host ""

# Check Maven
Write-Host "Checking Maven installation..." -ForegroundColor Yellow
mvn --version

Write-Host ""
Write-Host "?? Cleaning and compiling project..." -ForegroundColor Yellow
mvn clean compile

Write-Host ""
Write-Host "? Verification complete!" -ForegroundColor Green
Write-Host "If no errors above, the project is ready for development." -ForegroundColor White
