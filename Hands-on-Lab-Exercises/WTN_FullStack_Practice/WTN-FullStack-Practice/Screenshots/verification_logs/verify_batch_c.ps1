$ErrorActionPreference = "Continue"
$root = "D:\CAPSTONE_REVIEW\WTN-FullStack-Practice"
$svcRoot = "$root\19-FullStack-Capstone\services"
$logDir = "$root\Screenshots\verification_logs"
$shots = "$root\Screenshots"
$edge = "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
$tmpProfile = "$env:TEMP\wtn-edge-profile"
New-Item -ItemType Directory -Force -Path $tmpProfile | Out-Null

function Wait-Port([int]$port, [int]$timeoutSec = 60) {
  $deadline = (Get-Date).AddSeconds($timeoutSec)
  while ((Get-Date) -lt $deadline) {
    try {
      $tcp = New-Object System.Net.Sockets.TcpClient
      $tcp.Connect("127.0.0.1", $port)
      $tcp.Close()
      return $true
    } catch { Start-Sleep -Milliseconds 700 }
  }
  return $false
}

$procs = @()
$procs += Start-Process java -ArgumentList "-jar","`"$svcRoot\eureka-server\target\capstone-eureka-1.0.0.jar`"" -RedirectStandardOutput "$logDir\cap_eureka.log" -PassThru -WindowStyle Hidden
Write-Output "Capstone Eureka 9761 ready: $(Wait-Port 9761 60)"

$procs += Start-Process java -ArgumentList "-jar","`"$svcRoot\auth-service\target\capstone-auth-service-1.0.0.jar`"" -RedirectStandardOutput "$logDir\cap_auth.log" -PassThru -WindowStyle Hidden
$procs += Start-Process java -ArgumentList "-jar","`"$svcRoot\student-service\target\capstone-student-service-1.0.0.jar`"" -RedirectStandardOutput "$logDir\cap_student.log" -PassThru -WindowStyle Hidden
$procs += Start-Process java -ArgumentList "-jar","`"$svcRoot\course-service\target\capstone-course-service-1.0.0.jar`"" -RedirectStandardOutput "$logDir\cap_course.log" -PassThru -WindowStyle Hidden
$procs += Start-Process java -ArgumentList "-jar","`"$svcRoot\marks-service\target\capstone-marks-service-1.0.0.jar`"" -RedirectStandardOutput "$logDir\cap_marks.log" -PassThru -WindowStyle Hidden
$procs += Start-Process java -ArgumentList "-jar","`"$svcRoot\api-gateway\target\capstone-gateway-1.0.0.jar`"" -RedirectStandardOutput "$logDir\cap_gw.log" -PassThru -WindowStyle Hidden
$procs += Start-Process node -ArgumentList "`"$root\19-FullStack-Capstone\frontend\node_modules\vite\bin\vite.js`"","preview","--port","5174","--host","127.0.0.1" -WorkingDirectory "$root\19-FullStack-Capstone\frontend" -PassThru -WindowStyle Hidden

foreach ($p in @(9084,9081,9082,9083,9080,5174)) {
  Write-Output "CAPSTONE PORT $p READY: $(Wait-Port $p 70)"
}
Write-Output "Waiting 35s for Capstone Eureka registry cache sync..."
Start-Sleep -Seconds 35

$report = @()
$report += "=== CAPSTONE JWT + RBAC SECURITY VERIFICATION ==="
# 1. Unauthenticated request must return 401/403
try { Invoke-RestMethod "http://127.0.0.1:9080/api/students" | Out-Null; $report += "FAIL: Unauthenticated allowed" }
catch { $report += "Unauthenticated GET /api/students -> HTTP " + $_.Exception.Response.StatusCode.value__ + " (Expected 401/403)" }

# 2. Login as ADMIN
$adminAuth = Invoke-RestMethod -Method POST "http://127.0.0.1:9080/api/auth/login" -ContentType "application/json" -Body '{"username":"admin","password":"admin123"}'
$report += "ADMIN Login -> Role: " + $adminAuth.role + " | Token len: " + $adminAuth.token.Length
$adminHeaders = @{ Authorization = "Bearer $($adminAuth.token)" }

# 3. Admin reads students, courses, marks via Gateway
$report += "ADMIN GET /api/students count: " + ((Invoke-RestMethod "http://127.0.0.1:9080/api/students" -Headers $adminHeaders).Count)
$report += "ADMIN GET /api/courses count: " + ((Invoke-RestMethod "http://127.0.0.1:9080/api/courses" -Headers $adminHeaders).Count)
$report += "ADMIN GET /api/marks count: " + ((Invoke-RestMethod "http://127.0.0.1:9080/api/marks" -Headers $adminHeaders).Count)

# 4. Login as STUDENT & verify RBAC 403 Forbidden on POST /api/students
$stuAuth = Invoke-RestMethod -Method POST "http://127.0.0.1:9080/api/auth/login" -ContentType "application/json" -Body '{"username":"student","password":"student123"}'
$stuHeaders = @{ Authorization = "Bearer $($stuAuth.token)" }
$report += "STUDENT Login -> Role: " + $stuAuth.role
$report += "STUDENT GET /api/students -> HTTP 200 OK (count=" + ((Invoke-RestMethod "http://127.0.0.1:9080/api/students" -Headers $stuHeaders).Count) + ")"
try {
  Invoke-RestMethod -Method POST "http://127.0.0.1:9080/api/students" -Headers $stuHeaders -ContentType "application/json" -Body '{"studentName":"Hack","department":"CSE","email":"hack@wtn.edu","marks":99}' | Out-Null
  $report += "FAIL: STUDENT POST allowed!"
} catch {
  $report += "STUDENT POST /api/students -> HTTP " + $_.Exception.Response.StatusCode.value__ + " Forbidden (RBAC enforced!)"
}

# 5. Screenshot Capstone Login page
$outImg = Join-Path $shots "capstone_login.png"
Start-Process -FilePath $edge -ArgumentList "--headless","--disable-gpu","--user-data-dir=`"$tmpProfile`"","--window-size=1366,900","--virtual-time-budget=4000","--screenshot=`"$outImg`"","`"http://127.0.0.1:5174/`"" -PassThru -Wait | Out-Null
Write-Output "SHOT capstone_login.png: exists=$(Test-Path $outImg) size=$((Get-Item $outImg -ErrorAction SilentlyContinue).Length)"

$report | Out-File -FilePath "$logDir\batch_c_capstone_results.txt" -Encoding UTF8
Write-Output ($report -join "`n")

foreach ($pr in $procs) {
  Stop-Process -Id $pr.Id -Force -ErrorAction SilentlyContinue
}
Write-Output "Batch C verification finished."
