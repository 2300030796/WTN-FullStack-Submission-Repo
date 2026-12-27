# Start all Backend Mini-Project services in the background
# Prerequisites: MySQL 8.0 running (root/root) and Kafka running (docker compose up -d in 12-Kafka)

$root = "D:\CAPSTONE_REVIEW\WTN-FullStack-Practice"
$logDir = Join-Path $PSScriptRoot "logs"
New-Item -ItemType Directory -Force -Path $logDir | Out-Null

$services = @(
  @{ Name="eureka-server";   Jar="$root\09-Eureka-Feign-Service-Discovery\eureka-server\target\eureka-server-1.0.0.jar"; Port=8761; Wait=8 },
  @{ Name="student-service"; Jar="$root\09-Eureka-Feign-Service-Discovery\student-service\target\student-service-eureka-1.0.0.jar"; Port=8081; Wait=3 },
  @{ Name="course-service";  Jar="$root\09-Eureka-Feign-Service-Discovery\course-service\target\course-service-eureka-1.0.0.jar"; Port=8082; Wait=3 },
  @{ Name="marks-service";   Jar="$root\09-Eureka-Feign-Service-Discovery\marks-service\target\marks-service-feign-1.0.0.jar"; Port=8083; Wait=3 },
  @{ Name="api-gateway";     Jar="$root\10-Spring-Cloud-Gateway\target\api-gateway-1.0.0.jar"; Port=8080; Wait=3 },
  @{ Name="resilience4j";    Jar="$root\11-Resilience4J\target\resilience4j-demo-1.0.0.jar"; Port=8084; Wait=2 },
  @{ Name="kafka-producer";  Jar="$root\12-Kafka\student-producer\target\student-producer-1.0.0.jar"; Port=8085; Wait=2 },
  @{ Name="kafka-consumer";  Jar="$root\12-Kafka\marks-consumer\target\marks-consumer-1.0.0.jar"; Port=8086; Wait=2 },
  @{ Name="swagger-api";     Jar="$root\06-Swagger-OpenAPI\target\swagger-openapi-1.0.0.jar"; Port=8096; Wait=2 }
)

foreach ($svc in $services) {
  if (-not (Test-Path $svc.Jar)) {
    Write-Warning "JAR missing for $($svc.Name): $($svc.Jar)"
    continue
  }
  $out = Join-Path $logDir "$($svc.Name).log"
  $err = Join-Path $logDir "$($svc.Name).err.log"
  $proc = Start-Process -FilePath "java" -ArgumentList "-jar", "`"$($svc.Jar)`"" -RedirectStandardOutput $out -RedirectStandardError $err -PassThru -WindowStyle Hidden
  Write-Output "Started $($svc.Name) (PID $($proc.Id)) on port $($svc.Port)"
  Start-Sleep -Seconds $svc.Wait
}
