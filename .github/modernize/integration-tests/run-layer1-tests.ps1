$ErrorActionPreference = 'Continue'

$docker = Get-Command docker -ErrorAction SilentlyContinue
if ($docker) {
    docker info *> $null
    if ($LASTEXITCODE -eq 0) {
        Write-Output 'Docker is available.'
    } else {
        Write-Output 'Docker is unavailable; continuing with the configured H2 test fallback.'
    }
} else {
    Write-Output 'Docker CLI is unavailable; continuing with the configured H2 test fallback.'
}

$repositoryRoot = Resolve-Path (Join-Path $PSScriptRoot '..\..\..')
Push-Location $repositoryRoot
try {
    & .\mvnw.cmd verify -Dgroups=Layer1
    $testExitCode = $LASTEXITCODE
} finally {
    Pop-Location
}

if ($testExitCode -eq 0) {
    Write-Output 'Layer 1 integration tests PASSED'
} else {
    Write-Output 'Layer 1 integration tests FAILED'
}

exit $testExitCode
