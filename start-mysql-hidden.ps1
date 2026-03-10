$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$logDir = Join-Path $projectRoot 'logs'
$bootstrapLog = Join-Path $logDir 'mysql-bootstrap.log'
$mysqlExe = 'D:\mysql-8.0.36-winx64\bin\mysqld.exe'
$mysqlIni = 'D:\mysql-8.0.36-winx64\my.ini'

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

Write-Log 'MySQL start request received.'

if (Test-Port 3306) {
    Write-Log 'MySQL is already running.'
    exit 0
}

if (-not (Test-Path $mysqlExe)) {
    throw "未找到 MySQL：$mysqlExe"
}

if (-not (Test-Path $mysqlIni)) {
    throw "未找到 MySQL 配置：$mysqlIni"
}

Start-Process -FilePath $mysqlExe -ArgumentList "--defaults-file=$mysqlIni" -WorkingDirectory (Split-Path $mysqlExe) -WindowStyle Hidden | Out-Null

for ($i = 0; $i -lt 15; $i++) {
    Start-Sleep -Seconds 1
    if (Test-Port 3306) {
        Write-Log 'MySQL started successfully on 127.0.0.1:3306.'
        exit 0
    }
}

throw 'MySQL 已启动，但 15 秒内 3306 没有响应。'
