Write-Host "Starting AlperenBooks Application..." -ForegroundColor Green
Write-Host ""

# Set JAVA_HOME
$env:JAVA_HOME = "C:\Program Files\Java\jdk-24"

# Start the application
Write-Host "Starting Spring Boot application..." -ForegroundColor Yellow
& .\mvnw.cmd spring-boot:run

Write-Host ""
Write-Host "Application started! Opening browser..." -ForegroundColor Green
Start-Sleep -Seconds 3
Start-Process "http://localhost:8086"

Write-Host "Press any key to exit..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
