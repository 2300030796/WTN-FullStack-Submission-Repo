$ErrorActionPreference = "Continue"
$root = "D:\CAPSTONE_REVIEW\WTN-FullStack-Practice"
$logDir = "$root\Screenshots\verification_logs"
$shots = "$root\Screenshots"
$chrome = "C:\Program Files\Google\Chrome\Application\chrome.exe"
New-Item -ItemType Directory -Force -Path $logDir, $shots | Out-Null

# Clean up any leftover java/vite/python processes from WTN
Get-CimInstance Win32_Process | Where-Object { $_.CommandLine -like "*WTN-FullStack-Practice*" -and $_.Name -in @("java.exe","node.exe","python.exe") } | ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Start-Sleep -Seconds 2

$procs = @()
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

# Start Batch A: ex01(8091), ex02(8092), ex03(8093), ex04(8094), ex06(8096), React(5173), Angular(4200)
$svcs = @(
  @{ Name="ex01"; Port=8091; Jar="$root\01-Spring-REST-API\target\spring-rest-api-1.0.0.jar" },
  @{ Name="ex02"; Port=8092; Jar="$root\02-Spring-Data-JPA-MySQL\target\spring-data-jpa-mysql-1.0.0.jar" },
  @{ Name="ex03"; Port=8093; Jar="$root\03-Advanced-JPA\target\advanced-jpa-1.0.0.jar" },
  @{ Name="ex04"; Port=8094; Jar="$root\04-Exception-Handling-Validation\target\exception-handling-validation-1.0.0.jar" },
  @{ Name="ex06"; Port=8096; Jar="$root\06-Swagger-OpenAPI\target\swagger-openapi-1.0.0.jar" }
)
foreach ($s in $svcs) {
  $procs += Start-Process -FilePath "java" -ArgumentList "-jar", "`"$($s.Jar)`"" -RedirectStandardOutput "$logDir\$($s.Name)_run.log" -RedirectStandardError "$logDir\$($s.Name)_err.log" -PassThru -WindowStyle Hidden
}
$procs += Start-Process -FilePath "node" -ArgumentList "`"$root\14-React-HandsOn\node_modules\vite\bin\vite.js`"","preview","--port","5173","--host","127.0.0.1" -WorkingDirectory "$root\14-React-HandsOn" -PassThru -WindowStyle Hidden
$procs += Start-Process -FilePath "python" -ArgumentList "-m","http.server","4200","--bind","127.0.0.1" -WorkingDirectory "$root\17-Angular-HandsOn\dist\wtn-angular-handson\browser" -PassThru -WindowStyle Hidden

Write-Output "Waiting for Batch A ports..."
foreach ($p in @(8091,8092,8093,8094,8096,5173,4200)) {
  $ready = Wait-Port -port $p -timeoutSec 60
  Write-Output "PORT $p READY: $ready"
}

# Run real API tests & save verbatim logs
$report = @()
$report += "=== EX01 REST API (8091) ==="
$report += (Invoke-RestMethod "http://127.0.0.1:8091/students" | ConvertTo-Json -Compress)

$report += "=== EX02 JPA & MYSQL (8092) ==="
$report += "ALL COUNT: " + ((Invoke-RestMethod "http://127.0.0.1:8092/students").Count)
$report += "CSE DEPT: " + (Invoke-RestMethod "http://127.0.0.1:8092/students/department/CSE" | ConvertTo-Json -Compress)
$report += "MARKS > 85: " + (Invoke-RestMethod "http://127.0.0.1:8092/students/marks-above/85" | ConvertTo-Json -Compress)

$report += "=== EX03 ADVANCED JPA (8093) ==="
$report += "PAGINATED: " + (Invoke-RestMethod "http://127.0.0.1:8093/api/adv-students?page=0&size=2&sortBy=marks&direction=desc" | ConvertTo-Json -Depth 3 -Compress)
$report += "DEPT SUMMARY: " + (Invoke-RestMethod "http://127.0.0.1:8093/api/adv-students/department-summary" | ConvertTo-Json -Compress)
$report += "COURSE CS301: " + ((Invoke-RestMethod "http://127.0.0.1:8093/api/adv-students/course/CS301").studentName -join ", ")
$report += "CITY BENGALURU: " + ((Invoke-RestMethod "http://127.0.0.1:8093/api/adv-students/city/Bengaluru").studentName -join ", ")

$report += "=== EX04 VALIDATION & EXCEPTIONS (8094) ==="
try { Invoke-RestMethod "http://127.0.0.1:8094/students/999" | Out-Null } catch {
  $report += "404 StudentNotFoundException: " + $_.ErrorDetails.Message
}
try { Invoke-RestMethod -Method PATCH "http://127.0.0.1:8094/students/1/marks?marks=120" | Out-Null } catch {
  $report += "400 InvalidMarksException: " + $_.ErrorDetails.Message
}
try {
  Invoke-RestMethod -Method POST "http://127.0.0.1:8094/students" -ContentType "application/json" -Body '{"studentName":"","department":"CSE","email":"bad","marks":150}' | Out-Null
} catch {
  $report += "400 @Valid Failure: " + $_.ErrorDetails.Message
}

$report += "=== EX06 SWAGGER OPENAPI (8096) ==="
$apiDocs = Invoke-RestMethod "http://127.0.0.1:8096/api-docs"
$report += "OpenAPI version: " + $apiDocs.openapi + " | Title: " + $apiDocs.info.title + " | Paths: " + (($apiDocs.paths.PSObject.Properties.Name) -join ", ")

$report | Out-File -FilePath "$logDir\batch_a_api_results.txt" -Encoding UTF8
Write-Output ($report -join "`n")

# Capture GENUINE headless Chrome screenshots
Write-Output "=== CAPTURING GENUINE CHROME SCREENSHOTS ==="
$urls = @(
  @{ File="swagger_ui.png"; Url="http://127.0.0.1:8096/swagger-ui/index.html"; Wait=6000 },
  @{ File="react_home.png"; Url="http://127.0.0.1:5173/"; Wait=3000 },
  @{ File="react_students_crud.png"; Url="http://127.0.0.1:5173/students"; Wait=4000 },
  @{ File="angular_dashboard.png"; Url="http://127.0.0.1:4200/"; Wait=5000 }
)
foreach ($u in $urls) {
  $outImg = Join-Path $shots $u.File
  & $chrome --headless=new --disable-gpu --window-size=1366,900 --virtual-time-budget=$($u.Wait) --screenshot="$outImg" $u.Url 2>$null
  Write-Output "SHOT $($u.File): exists=$(Test-Path $outImg) size=$((Get-Item $outImg -ErrorAction SilentlyContinue).Length)"
}

# Stop Batch A cleanly
foreach ($pr in $procs) {
  Stop-Process -Id $pr.Id -Force -ErrorAction SilentlyContinue
}
Write-Output "Batch A verification finished."
