$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$logDir = Join-Path $projectRoot 'logs'
$bootstrapLog = Join-Path $logDir 'backend-bootstrap.log'
$jdkHome = 'D:\project\2.国际物流\.tools\jdk\jdk-17.0.18+8'
$javaw = Join-Path $jdkHome 'bin\javaw.exe'
$jarPath = Join-Path $projectRoot 'ruoyi-admin\target\ruoyi-admin.jar'
$redisExe = 'D:\project\2.国际物流\tools\redis\redis-win\redis-server.exe'
$redisConfig = 'D:\project\2.国际物流\tools\redis\redis-win\redis.windows.conf'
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

function Get-BackendProcess {
    Get-CimInstance Win32_Process -Filter "Name = 'java.exe' OR Name = 'javaw.exe'" |
        Where-Object { $_.CommandLine -like '*ruoyi-admin.jar*' }
}

Write-Log 'Start request received.'

if (-not (Test-Path $javaw)) {
    throw "未找到 JDK：$javaw"
}

if (-not (Test-Path $jarPath)) {
    throw "未找到后端 jar：$jarPath"
}

$runningProcess = Get-BackendProcess | Select-Object -First 1
if ($runningProcess -or (Test-Port 8080)) {
    Write-Log 'Backend is already running.'
    exit 0
}

if (-not (Test-Port 6379)) {
    if ((Test-Path $redisExe) -and (Test-Path $redisConfig)) {
        Start-Process -FilePath $redisExe -ArgumentList $redisConfig -WorkingDirectory (Split-Path $redisExe) -WindowStyle Hidden | Out-Null
        Start-Sleep -Seconds 2
        Write-Log 'Redis was not running and has been started.'
    } else {
        Write-Log 'Redis is not running and the Redis executable or config file was not found.'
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
    throw 'MySQL 3306 未启动，后端无法启动。'
}

Start-Process -FilePath $javaw `
    -ArgumentList '--add-opens=java.base/java.lang=ALL-UNNAMED', '-jar', $jarPath `
    -WorkingDirectory $projectRoot `
    -WindowStyle Hidden | Out-Null

for ($i = 0; $i -lt 20; $i++) {
    Start-Sleep -Seconds 1
    if (Test-Port 8080) {
        Write-Log 'Backend started successfully on http://localhost:8080.'
        exit 0
    }
}

throw '后端进程已启动，但 20 秒内 8080 没有响应，请检查 logs。'
