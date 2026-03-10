$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$logDir = Join-Path $projectRoot 'logs'
$bootstrapLog = Join-Path $logDir 'backend-bootstrap.log'
$jarPath = Join-Path $projectRoot 'ruoyi-admin\target\ruoyi-admin.jar'
$mysqlExe = 'D:\mysql-8.0.36-winx64\bin\mysqld.exe'
$mysqlIni = 'D:\mysql-8.0.36-winx64\my.ini'

function Resolve-Javaw {
    $candidates = Get-ChildItem 'D:\project' -Directory | ForEach-Object {
        $javawPath = Join-Path $_.FullName '.tools\jdk\jdk-17.0.18+8\bin\javaw.exe'
        if (Test-Path $javawPath) {
            $javawPath
        }
    }

    return $candidates | Select-Object -First 1
}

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

$javaw = Resolve-Javaw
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

Write-Log 'Backend start request received.'

if (-not (Test-Path $javaw)) {
    throw "JDK executable not found: $javaw"
}

if (-not (Test-Path $jarPath)) {
    throw "Backend jar not found: $jarPath"
}

if (Test-Port 8080) {
    Write-Log 'Backend is already running.'
    return
}

if (-not (Test-Port 6379)) {
    if ((Test-Path $redisExe) -and (Test-Path $redisConfig)) {
        Start-Process -FilePath $redisExe -ArgumentList $redisConfig -WorkingDirectory (Split-Path $redisExe) -WindowStyle Hidden | Out-Null
        Start-Sleep -Seconds 2
        Write-Log 'Redis was not running and has been started.'
    } else {
        Write-Log 'Redis is not running and the executable or config file was not found.'
    }
}

if (-not (Test-Port 3306)) {
    $mysqlService = Get-Service | Where-Object {
        $_.Name -match 'mysql' -or $_.DisplayName -match 'mysql'
    } | Select-Object -First 1

    if ($mysqlService -and $mysqlService.Status -ne 'Running') {
        Start-Service -Name $mysqlService.Name
        Start-Sleep -Seconds 3
        Write-Log "MySQL service $($mysqlService.Name) has been started."
    } elseif ((Test-Path $mysqlExe) -and (Test-Path $mysqlIni)) {
        Start-Process -FilePath $mysqlExe -ArgumentList "--defaults-file=$mysqlIni" -WorkingDirectory (Split-Path $mysqlExe) -WindowStyle Hidden | Out-Null
        Start-Sleep -Seconds 3
        Write-Log 'Standalone MySQL has been started.'
    }
}

if (-not (Test-Port 3306)) {
    throw 'MySQL port 3306 is not available, backend cannot start.'
}

Start-Process -FilePath $javaw `
    -ArgumentList '--add-opens=java.base/java.lang=ALL-UNNAMED', '-jar', $jarPath `
    -WorkingDirectory $projectRoot `
    -WindowStyle Hidden | Out-Null

for ($i = 0; $i -lt 20; $i++) {
    Start-Sleep -Seconds 1
    if (Test-Port 8080) {
        Write-Log 'Backend started successfully on http://localhost:8080.'
        return
    }
}

throw 'Backend process started, but port 8080 did not respond within 20 seconds.'
