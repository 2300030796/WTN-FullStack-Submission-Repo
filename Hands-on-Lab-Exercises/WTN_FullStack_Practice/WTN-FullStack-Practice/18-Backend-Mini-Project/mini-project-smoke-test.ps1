# Smoke test for Backend Mini-Project services
$ErrorActionPreference = "Continue"
Write-Output "=== 1. Student Service via Gateway ==="
(Invoke-RestMethod http://localhost:8080/api/students | ConvertTo-Json -Depth 2)
Write-Output "=== 2. Course Service via Gateway ==="
(Invoke-RestMethod http://localhost:8080/api/courses | ConvertTo-Json -Depth 2)
Write-Output "=== 3. OpenFeign Marks Report via Gateway ==="
(Invoke-RestMethod http://localhost:8080/api/marks/report/1 | ConvertTo-Json -Depth 4)
Write-Output "=== 4. Resilience4J State ==="
(Invoke-RestMethod http://localhost:8084/api/resilience/state | ConvertTo-Json)
Write-Output "=== 5. Kafka Publish & Consume ==="
Invoke-RestMethod -Method POST -Uri http://localhost:8085/api/students/register -ContentType "application/json" -Body '{"studentId":201,"studentName":"Smoke Test","department":"CSE","email":"smoke@wtn.edu"}' | ConvertTo-Json
Start-Sleep -Seconds 2
(Invoke-RestMethod http://localhost:8086/api/events | ConvertTo-Json -Depth 4)
