$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$logDir = Join-Path $projectRoot 'logs'
$bootstrapLog = Join-Path $logDir 'redis-bootstrap.log'
$redisExe = 'D:\project\2.国际物流\tools\redis\redis-win\redis-server.exe'
$redisConfig = 'D:\project\2.国际物流\tools\redis\redis-win\redis.windows.conf'

New-Item -ItemType Directory -Path $logDir -Force | Out-Null

function Write-Log {
    param([string]$Message)
    $timestamp = Get-Date -Format 'yyyy-MM-dd HH:mm:ss'
    Add-Content -Path $bootstrapLog -Value "[$timestamp] $Message"
}

function Test-Port {
    param([int]$Port)
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $async = $client.BeginConnect('127.0.0.1', $Port, $null, $null)
        if (-not $async.AsyncWaitHandle.WaitOne(1500, $false)) {
            return $false
        }
        $null = $client.EndConnect($async)
        return $true
    } catch {
        return $false
    } finally {
        $client.Close()
    }
}

Write-Log 'Redis start request received.'

if (Test-Port 6379) {
    Write-Log 'Redis is already running.'
    exit 0
}

if (-not (Test-Path $redisExe)) {
    throw "未找到 Redis：$redisExe"
}

if (-not (Test-Path $redisConfig)) {
    throw "未找到 Redis 配置：$redisConfig"
}

Start-Process -FilePath $redisExe -ArgumentList $redisConfig -WorkingDirectory (Split-Path $redisExe) -WindowStyle Hidden | Out-Null

for ($i = 0; $i -lt 15; $i++) {
    Start-Sleep -Seconds 1
    if (Test-Port 6379) {
        Write-Log 'Redis started successfully on 127.0.0.1:6379.'
        exit 0
    }
}

throw 'Redis 已启动，但 15 秒内 6379 没有响应。'
