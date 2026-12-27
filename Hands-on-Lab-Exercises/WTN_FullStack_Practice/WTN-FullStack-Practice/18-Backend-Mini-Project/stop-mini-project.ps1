# Stop all Java processes started from WTN-FullStack-Practice JARs
Get-CimInstance Win32_Process -Filter "Name = 'java.exe'" |
  Where-Object { $_.CommandLine -like "*WTN-FullStack-Practice*" } |
  ForEach-Object {
    Write-Output "Stopping PID $($_.ProcessId): $($_.CommandLine)"
    Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue
  }
