$ErrorActionPreference = "Continue"
$root = "D:\CAPSTONE_REVIEW\WTN-FullStack-Practice"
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
$eureka = Start-Process java -ArgumentList "-jar","`"$root\09-Eureka-Feign-Service-Discovery\eureka-server\target\eureka-server-1.0.0.jar`"" -RedirectStandardOutput "$logDir\eureka.log" -RedirectStandardError "$logDir\eureka.err.log" -PassThru -WindowStyle Hidden
$procs += $eureka
Write-Output "Eureka 8761 ready: $(Wait-Port 8761 60)"

$stu = Start-Process java -ArgumentList "-jar","`"$root\09-Eureka-Feign-Service-Discovery\student-service\target\student-service-eureka-1.0.0.jar`"" -RedirectStandardOutput "$logDir\ms_student.log" -RedirectStandardError "$logDir\ms_student.err.log" -PassThru -WindowStyle Hidden
$crs = Start-Process java -ArgumentList "-jar","`"$root\09-Eureka-Feign-Service-Discovery\course-service\target\course-service-eureka-1.0.0.jar`"" -RedirectStandardOutput "$logDir\ms_course.log" -RedirectStandardError "$logDir\ms_course.err.log" -PassThru -WindowStyle Hidden
$mrk = Start-Process java -ArgumentList "-jar","`"$root\09-Eureka-Feign-Service-Discovery\marks-service\target\marks-service-feign-1.0.0.jar`"" -RedirectStandardOutput "$logDir\ms_marks.log" -RedirectStandardError "$logDir\ms_marks.err.log" -PassThru -WindowStyle Hidden
$gw  = Start-Process java -ArgumentList "-jar","`"$root\10-Spring-Cloud-Gateway\target\api-gateway-1.0.0.jar`"" -RedirectStandardOutput "$logDir\ms_gw.log" -RedirectStandardError "$logDir\ms_gw.err.log" -PassThru -WindowStyle Hidden
$r4j = Start-Process java -ArgumentList "-jar","`"$root\11-Resilience4J\target\resilience4j-demo-1.0.0.jar`"" -RedirectStandardOutput "$logDir\ms_r4j.log" -RedirectStandardError "$logDir\ms_r4j.err.log" -PassThru -WindowStyle Hidden
$kp  = Start-Process java -ArgumentList "-jar","`"$root\12-Kafka\student-producer\target\student-producer-1.0.0.jar`"" -RedirectStandardOutput "$logDir\ms_kp.log" -RedirectStandardError "$logDir\ms_kp.err.log" -PassThru -WindowStyle Hidden
$kc  = Start-Process java -ArgumentList "-jar","`"$root\12-Kafka\marks-consumer\target\marks-consumer-1.0.0.jar`"" -RedirectStandardOutput "$logDir\ms_kc.log" -RedirectStandardError "$logDir\ms_kc.err.log" -PassThru -WindowStyle Hidden
$procs += @($stu, $crs, $mrk, $gw, $r4j, $kp, $kc)

foreach ($p in @(8081,8082,8083,8080,8084,8085,8086)) {
  Write-Output "PORT $p READY: $(Wait-Port $p 70)"
}
Write-Output "Waiting 18s for Eureka service registry sync..."
Start-Sleep -Seconds 18

$report = @()
$report += "=== 09 EUREKA APPS ==="
$appsXml = Invoke-RestMethod "http://127.0.0.1:8761/eureka/apps"
$report += "Registered apps: " + (($appsXml.applications.application.name) -join ", ")

$report += "=== 09 OPENFEIGN REPORT (DIRECT :8083) ==="
$report += (Invoke-RestMethod "http://127.0.0.1:8083/marks/report/1" | ConvertTo-Json -Depth 4 -Compress)

$report += "=== 10 SPRING CLOUD GATEWAY (:8080) ==="
$report += "GW /api/students: " + ((Invoke-RestMethod "http://127.0.0.1:8080/api/students").Count) + " records"
$report += "GW /api/courses: " + ((Invoke-RestMethod "http://127.0.0.1:8080/api/courses").Count) + " records"
$report += "GW /api/marks/report/1: " + (Invoke-RestMethod "http://127.0.0.1:8080/api/marks/report/1" | ConvertTo-Json -Depth 4 -Compress)

$report += "=== 11 RESILIENCE4J (CLOSED -> COURSE DOWN -> OPEN + FALLBACK) ==="
$report += "Healthy call: " + (Invoke-RestMethod "http://127.0.0.1:8084/api/resilience/courses/1" | ConvertTo-Json -Compress)
Write-Output "Stopping course-service (:8082) to simulate failure..."
Stop-Process -Id $crs.Id -Force -ErrorAction SilentlyContinue
Start-Sleep -Seconds 2
$report += "Failure call 1: " + (Invoke-RestMethod "http://127.0.0.1:8084/api/resilience/courses/1" | ConvertTo-Json -Compress)
$report += "Failure call 2: " + (Invoke-RestMethod "http://127.0.0.1:8084/api/resilience/courses/1" | ConvertTo-Json -Compress)
$report += "State after failures: " + (Invoke-RestMethod "http://127.0.0.1:8084/api/resilience/state" | ConvertTo-Json -Compress)
$report += "Failure call 3 (OPEN circuit): " + (Invoke-RestMethod "http://127.0.0.1:8084/api/resilience/courses/1" | ConvertTo-Json -Compress)

$report += "=== 12 APACHE KAFKA (PRODUCER :8085 -> BROKER :9092 -> CONSUMER :8086) ==="
$pub = Invoke-RestMethod -Method POST "http://127.0.0.1:8085/api/students/register" -ContentType "application/json" -Body '{"studentId":501,"studentName":"Meera Krishnan","department":"IT","email":"meera@wtn.edu"}'
$report += "PRODUCER: " + ($pub | ConvertTo-Json -Compress)
Start-Sleep -Seconds 4
$con = Invoke-RestMethod "http://127.0.0.1:8086/api/events"
$report += "CONSUMER: " + ($con | ConvertTo-Json -Depth 4 -Compress)

# Screenshot Eureka Dashboard!
$outImg = Join-Path $shots "eureka_dashboard.png"
Start-Process -FilePath $edge -ArgumentList "--headless","--disable-gpu","--user-data-dir=`"$tmpProfile`"","--window-size=1366,900","--virtual-time-budget=5000","--screenshot=`"$outImg`"","`"http://127.0.0.1:8761/`"" -PassThru -Wait | Out-Null
Write-Output "SHOT eureka_dashboard.png: exists=$(Test-Path $outImg) size=$((Get-Item $outImg -ErrorAction SilentlyContinue).Length)"

$report | Out-File -FilePath "$logDir\batch_b_cloud_kafka_results.txt" -Encoding UTF8
Write-Output ($report -join "`n")

foreach ($pr in $procs) {
  Stop-Process -Id $pr.Id -Force -ErrorAction SilentlyContinue
}
Write-Output "Batch B verification finished."
