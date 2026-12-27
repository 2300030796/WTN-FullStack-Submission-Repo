# Start all Full Stack Capstone Backend Services
$root = "D:\CAPSTONE_REVIEW\WTN-FullStack-Practice\19-FullStack-Capstone\services"
$logDir = Join-Path $PSScriptRoot "logs"
New-Item -ItemType Directory -Force -Path $logDir | Out-Null

$services = @(
  @{ Name="capstone-eureka";  Jar="$root\eureka-server\target\capstone-eureka-1.0.0.jar"; Port=9761; Wait=8 },
  @{ Name="capstone-auth";    Jar="$root\auth-service\target\capstone-auth-service-1.0.0.jar"; Port=9084; Wait=3 },
  @{ Name="capstone-student"; Jar="$root\student-service\target\capstone-student-service-1.0.0.jar"; Port=9081; Wait=3 },
  @{ Name="capstone-course";  Jar="$root\course-service\target\capstone-course-service-1.0.0.jar"; Port=9082; Wait=3 },
  @{ Name="capstone-marks";   Jar="$root\marks-service\target\capstone-marks-service-1.0.0.jar"; Port=9083; Wait=3 },
  @{ Name="capstone-gateway"; Jar="$root\api-gateway\target\capstone-gateway-1.0.0.jar"; Port=9080; Wait=3 }
)

foreach ($svc in $services) {
  $out = Join-Path $logDir "$($svc.Name).log"
  $err = Join-Path $logDir "$($svc.Name).err.log"
  $p = Start-Process -FilePath "java" -ArgumentList "-jar", "`"$($svc.Jar)`"" -RedirectStandardOutput $out -RedirectStandardError $err -PassThru -WindowStyle Hidden
  Write-Output "Started $($svc.Name) (PID $($p.Id)) on port $($svc.Port)"
  Start-Sleep -Seconds $svc.Wait
}
