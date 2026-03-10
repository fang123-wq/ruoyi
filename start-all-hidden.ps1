$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$logDir = Join-Path $projectRoot 'logs'
$bootstrapLog = Join-Path $logDir 'start-all.log'

New-Item -ItemType Directory -Path $logDir -Force | Out-Null

function Write-Log {
    param([string]$Message)
    $timestamp = Get-Date -Format 'yyyy-MM-dd HH:mm:ss'
    Add-Content -Path $bootstrapLog -Value "[$timestamp] $Message"
}

function Invoke-Step {
    param(
        [string]$Name,
        [string]$ScriptPath
    )

    Write-Log "$Name start."
    & $ScriptPath
    Write-Log "$Name ready."
}

Write-Log 'One-click startup request received.'

Invoke-Step -Name 'MySQL' -ScriptPath (Join-Path $projectRoot 'start-mysql-hidden.ps1')
Invoke-Step -Name 'Redis' -ScriptPath (Join-Path $projectRoot 'start-redis-hidden.ps1')
Invoke-Step -Name 'Backend' -ScriptPath (Join-Path $projectRoot 'start-backend-hidden.ps1')
Invoke-Step -Name 'Frontend' -ScriptPath (Join-Path $projectRoot 'start-frontend-hidden.ps1')

Write-Log 'All services are ready.'
