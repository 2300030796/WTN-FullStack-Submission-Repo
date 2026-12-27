$ErrorActionPreference = "Continue"
$root = "D:\CAPSTONE_REVIEW\WTN-FullStack-Practice"
$logDir = "$root\Screenshots\verification_logs"
$shots = "$root\Screenshots"
$edge = "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
$tmpProfile = "$env:TEMP\wtn-edge-profile"
New-Item -ItemType Directory -Force -Path $logDir, $shots, $tmpProfile | Out-Null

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

function Read-ErrBody($errRecord) {
  try {
    $stream = $errRecord.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    return $reader.ReadToEnd()
  } catch { return $errRecord.Exception.Message }
}

function Shot([string]$file, [string]$url, [int]$budgetMs = 6000) {
  $outImg = Join-Path $shots $file
  Start-Process -FilePath $edge -ArgumentList "--headless","--disable-gpu","--user-data-dir=`"$tmpProfile`"","--window-size=1366,900","--virtual-time-budget=$budgetMs","--screenshot=`"$outImg`"","`"$url`"" -PassThru -Wait | Out-Null
  Write-Output "SHOT $file -> exists=$(Test-Path $outImg) size=$((Get-Item $outImg -ErrorAction SilentlyContinue).Length)"
}

$procs = @()
$procs += Start-Process java -ArgumentList "-jar","`"$root\04-Exception-Handling-Validation\target\exception-handling-validation-1.0.0.jar`"" -PassThru -WindowStyle Hidden
$procs += Start-Process java -ArgumentList "-jar","`"$root\06-Swagger-OpenAPI\target\swagger-openapi-1.0.0.jar`"" -PassThru -WindowStyle Hidden
$procs += Start-Process node -ArgumentList "`"$root\14-React-HandsOn\node_modules\vite\bin\vite.js`"","preview","--port","5173","--host","127.0.0.1" -WorkingDirectory "$root\14-React-HandsOn" -PassThru -WindowStyle Hidden
$procs += Start-Process python -ArgumentList "-m","http.server","4200","--bind","127.0.0.1" -WorkingDirectory "$root\17-Angular-HandsOn\dist\wtn-angular-handson\browser" -PassThru -WindowStyle Hidden

Write-Output "Ports 8094=$(Wait-Port 8094) 8096=$(Wait-Port 8096) 5173=$(Wait-Port 5173) 4200=$(Wait-Port 4200)"

# Capture EX04 exact error JSON bodies
$ex04 = @("=== EX04 VALIDATION & EXCEPTION JSON RESPONSES ===")
try { Invoke-RestMethod "http://127.0.0.1:8094/students/999" | Out-Null } catch { $ex04 += "GET /students/999 (404): " + (Read-ErrBody $_) }
try { Invoke-RestMethod -Method PATCH "http://127.0.0.1:8094/students/1/marks?marks=120" | Out-Null } catch { $ex04 += "PATCH marks=120 (400): " + (Read-ErrBody $_) }
try { Invoke-RestMethod -Method POST "http://127.0.0.1:8094/students" -ContentType "application/json" -Body '{"studentName":"","department":"CSE","email":"bad-email","marks":150}' | Out-Null } catch { $ex04 += "POST invalid @Valid (400): " + (Read-ErrBody $_) }
try { Invoke-RestMethod -Method POST "http://127.0.0.1:8094/students" -ContentType "application/json" -Body '{"studentName":"Dup","department":"CSE","email":"aarav.sharma@wtn.edu","marks":80}' | Out-Null } catch { $ex04 += "POST duplicate email (409): " + (Read-ErrBody $_) }
$ex04 | Out-File "$logDir\ex04_validation_responses.txt" -Encoding UTF8
Write-Output ($ex04 -join "`n")

# Genuine Edge screenshots
Shot "swagger_ui.png" "http://127.0.0.1:8096/swagger-ui/index.html" 8000
Shot "react_home.png" "http://127.0.0.1:5173/" 4000
Shot "react_students_crud.png" "http://127.0.0.1:5173/students" 6000
Shot "angular_dashboard.png" "http://127.0.0.1:4200/" 8000

foreach ($pr in $procs) { Stop-Process -Id $pr.Id -Force -ErrorAction SilentlyContinue }
Write-Output "Batch A screenshots & EX04 complete."
