$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$frontendRoot = Join-Path $projectRoot 'ruoyi-ui'
$logDir = Join-Path $frontendRoot 'logs'
$bootstrapLog = Join-Path $logDir 'frontend-bootstrap.log'
$npmCmd = 'D:\Program Files\nodejs\npm.cmd'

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

Write-Log 'Frontend start request received.'

if (-not (Test-Path $npmCmd)) {
    throw "npm executable not found: $npmCmd"
}

if (-not (Test-Path $frontendRoot)) {
    throw "Frontend directory not found: $frontendRoot"
}

if (Test-Port 8081) {
    Write-Log 'Frontend is already running.'
    return
}

$outLog = Join-Path $frontendRoot 'frontend-live.out.log'
$errLog = Join-Path $frontendRoot 'frontend-live.err.log'

Start-Process -FilePath $npmCmd `
    -ArgumentList 'run', 'dev' `
    -WorkingDirectory $frontendRoot `
    -WindowStyle Hidden `
    -RedirectStandardOutput $outLog `
    -RedirectStandardError $errLog | Out-Null

for ($i = 0; $i -lt 30; $i++) {
    Start-Sleep -Seconds 1
    if (Test-Port 8081) {
        Write-Log 'Frontend started successfully on http://localhost:8081.'
        return
    }
}

throw 'Frontend process started, but port 8081 did not respond within 30 seconds.'
