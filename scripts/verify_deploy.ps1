param(
    [string]$BaseUrl = "http://localhost:8080/media-team-manager"
)

Write-Host "[1/2] 检查健康接口: $BaseUrl/health"
$health = Invoke-RestMethod -Uri "$BaseUrl/health" -Method Get -TimeoutSec 10
$health | ConvertTo-Json -Compress
if ($health.status -ne "UP") {
    Write-Error "健康检查未通过，请排查 MySQL 连接与环境变量 DB_URL / DB_PASSWORD"
    exit 1
}

Write-Host "[2/2] 检查登录页可达性: $BaseUrl/login"
$resp = Invoke-WebRequest -Uri "$BaseUrl/login" -UseBasicParsing -TimeoutSec 10
if ($resp.StatusCode -ne 200) {
    Write-Error "登录页返回异常状态码: $($resp.StatusCode)"
    exit 1
}

Write-Host "DEPLOY_VERIFY_OK"
