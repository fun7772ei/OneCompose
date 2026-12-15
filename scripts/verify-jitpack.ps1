param(
    [string]$Revision
)
$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$remote = -not [string]::IsNullOrWhiteSpace($Revision)
$checkVersion = if ($remote) { $Revision } else { '1.0.0-localcheck' }
$coordinate = "com.github.fun7772ei:OneCompose:$checkVersion"
$checkRoot = Join-Path $repoRoot 'build/verification'
$mavenRoot = Join-Path $checkRoot 'jitpack-m2'
$repository = if ($remote) { 'https://jitpack.io' } else { ([Uri]($mavenRoot + '/')).AbsoluteUri }
$mode = if ($remote) { 'remote' } else { 'local' }
$consumerRoot = Join-Path $checkRoot "jitpack-consumer-$mode"

if (-not $remote) {
    $saved = @{}
    foreach ($name in @('JITPACK', 'GROUP', 'ARTIFACT', 'VERSION')) {
        $saved[$name] = [Environment]::GetEnvironmentVariable($name, 'Process')
    }
    Push-Location -LiteralPath $repoRoot
    try {
        $env:JITPACK = 'true'
        $env:GROUP = 'com.github.fun7772ei'
        $env:ARTIFACT = 'OneCompose'
        $env:VERSION = $checkVersion
        & .\gradlew.bat :onecompose:publishReleasePublicationToMavenLocal "-Dmaven.repo.local=$mavenRoot" --console=plain
        if ($LASTEXITCODE -ne 0) { throw 'JitPack-coordinate publication failed.' }
    }
    finally {
        foreach ($name in $saved.Keys) {
            [Environment]::SetEnvironmentVariable($name, $saved[$name], 'Process')
        }
        Pop-Location
    }
}

$fixture = Join-Path $repoRoot 'verification/consumer'
$files = @(
    'settings.gradle.kts',
    'gradle.properties',
    'app/build.gradle.kts',
    'app/src/main/AndroidManifest.xml',
    'app/src/main/res/xml/consumer_lock_widget_info.xml',
    'app/src/main/res/xml/consumer_lock_widget_oneui_info.xml',
    'app/src/main/kotlin/io/github/fun7772ei/onecompose/consumer/MainActivity.kt',
    'app/src/main/kotlin/io/github/fun7772ei/onecompose/consumer/ConsumerLockWidgetProvider.kt'
)
foreach ($file in $files) {
    $dest = Join-Path $consumerRoot $file
    New-Item -ItemType Directory -Path (Split-Path -Parent $dest) -Force | Out-Null
    Copy-Item -LiteralPath (Join-Path $fixture $file) -Destination $dest -Force
}
foreach ($file in @('gradlew', 'gradlew.bat', 'gradle/wrapper/gradle-wrapper.jar', 'gradle/wrapper/gradle-wrapper.properties')) {
    $dest = Join-Path $consumerRoot $file
    New-Item -ItemType Directory -Path (Split-Path -Parent $dest) -Force | Out-Null
    Copy-Item -LiteralPath (Join-Path $repoRoot $file) -Destination $dest -Force
}
$localProps = Join-Path $repoRoot 'local.properties'
if (Test-Path -LiteralPath $localProps) {
    Copy-Item -LiteralPath $localProps -Destination (Join-Path $consumerRoot 'local.properties') -Force
}

Push-Location -LiteralPath $consumerRoot
try {
    & .\gradlew.bat clean :app:assembleDebug `
        "-Ponecompose.repository=$repository" "-Ponecompose.coordinate=$coordinate" '-Ponecompose.pomOnly=true' `
        --no-build-cache --refresh-dependencies --console=plain
    if ($LASTEXITCODE -ne 0) { throw "The $mode consumer build failed: $coordinate" }
    Write-Output "Verified $mode Maven POM consumer: $coordinate from $repository"
}
finally {
    Pop-Location
}
