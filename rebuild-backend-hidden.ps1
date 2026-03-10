$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$logDir = Join-Path $projectRoot 'logs'
$bootstrapLog = Join-Path $logDir 'backend-bootstrap.log'
$jdkHome = 'D:\project\2.国际物流\.tools\jdk\jdk-17.0.18+8'
$javaHome = $jdkHome
$mavenCmd = 'D:\project\2.国际物流\.tools\maven\apache-maven-3.9.9\bin\mvn.cmd'

New-Item -ItemType Directory -Path $logDir -Force | Out-Null

function Write-Log {
    param([string]$Message)
    $timestamp = Get-Date -Format 'yyyy-MM-dd HH:mm:ss'
    Add-Content -Path $bootstrapLog -Value "[$timestamp] $Message"
}

Write-Log 'Rebuild request received.'

if (-not (Test-Path $javaHome)) {
    throw "未找到 JDK：$javaHome"
}

if (-not (Test-Path $mavenCmd)) {
    throw "未找到 Maven：$mavenCmd"
}

$env:JAVA_HOME = $javaHome
$env:Path = "$javaHome\bin;$env:Path"

$buildOutput = Join-Path $logDir 'backend-build.log'
& $mavenCmd -DskipTests package *> $buildOutput
if ($LASTEXITCODE -ne 0) {
    throw "Maven 打包失败，请查看 $buildOutput"
}

Write-Log 'Rebuild completed successfully.'

& (Join-Path $projectRoot 'start-backend-hidden.ps1')
