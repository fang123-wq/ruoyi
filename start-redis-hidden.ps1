$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$logDir = Join-Path $projectRoot 'logs'
$bootstrapLog = Join-Path $logDir 'redis-bootstrap.log'

function Resolve-RedisFiles {
    $candidates = Get-ChildItem 'D:\project' -Directory | ForEach-Object {
        $exe = Join-Path $_.FullName 'tools\redis\redis-win\redis-server.exe'
        $config = Join-Path $_.FullName 'tools\redis\redis-win\redis.windows.conf'
        if ((Test-Path $exe) -and (Test-Path $config)) {
            [PSCustomObject]@{
                Exe = $exe
                Config = $config
            }
        }
    }

    return $candidates | Select-Object -First 1
}

$redisFiles = Resolve-RedisFiles
$redisExe = $redisFiles.Exe
$redisConfig = $redisFiles.Config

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
    return
}

if (-not (Test-Path $redisExe)) {
    throw "Redis executable not found: $redisExe"
}

if (-not (Test-Path $redisConfig)) {
    throw "Redis config not found: $redisConfig"
}

Start-Process -FilePath $redisExe -ArgumentList $redisConfig -WorkingDirectory (Split-Path $redisExe) -WindowStyle Hidden | Out-Null

for ($i = 0; $i -lt 15; $i++) {
    Start-Sleep -Seconds 1
    if (Test-Port 6379) {
        Write-Log 'Redis started successfully on 127.0.0.1:6379.'
        return
    }
}

throw 'Redis process started, but port 6379 did not respond within 15 seconds.'
