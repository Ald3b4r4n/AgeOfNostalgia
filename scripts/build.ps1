<#
.SYNOPSIS
  Compila o Age of Nostalgia (Android via Gradle + Windows), copia os pacotes para dist\
  e apaga todos os resíduos de build. Ao final fica só a build atual em dist\.
  Sem Android Studio e sem emulador: só Gradle, JDK 17+ e o Android SDK/NDK.

.EXAMPLE
  .\scripts\build.ps1                 # versão do gradle.properties
  .\scripts\build.ps1 -Version 1.1.0
#>
param(
    [string]$Version
)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

if (-not $Version) {
    $Version = (Select-String -Path gradle.properties -Pattern '^nostalgia\.version=(.+)$').Matches[0].Groups[1].Value.Trim()
}
if (-not (Test-Path keystore.properties) -and -not $env:NOSTALGIA_KEYSTORE_PATH) {
    throw 'keystore.properties não encontrado: o APK de release precisa ser assinado.'
}
if (-not (Test-Path engine\openaok\src)) {
    git submodule update --init --recursive
}
# JDK 17 do Android SDK, se o JAVA_HOME não estiver definido.
if (-not $env:JAVA_HOME -and $env:ANDROID_HOME) {
    $jdk = Get-ChildItem (Join-Path $env:ANDROID_HOME 'jdk17') -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($jdk) { $env:JAVA_HOME = $jdk.FullName }
}
Write-Host "==> Age of Nostalgia $Version" -ForegroundColor Cyan

# Somente a build atual fica em dist\.
if (Test-Path dist) { Remove-Item dist -Recurse -Force }
New-Item -ItemType Directory dist | Out-Null

$gradleArgs = @("-Pnostalgia.version=$Version", '--console=plain')
& .\gradlew.bat @gradleArgs :core:test :android:assembleRelease :desktop:packageExe :desktop:packageMsi
if ($LASTEXITCODE -ne 0) { throw 'Falha na build do Gradle.' }

$apk = Get-ChildItem android\build\outputs\apk\release -Filter *.apk | Select-Object -First 1
Copy-Item $apk.FullName "dist\AgeOfNostalgia-$Version-android.apk"
Copy-Item "desktop\build\compose\binaries\main\exe\AgeOfNostalgia-$Version.exe" "dist\AgeOfNostalgia-$Version-windows-setup.exe"
Copy-Item "desktop\build\compose\binaries\main\msi\AgeOfNostalgia-$Version.msi" "dist\AgeOfNostalgia-$Version-windows.msi"

Get-ChildItem dist | ForEach-Object {
    $hash = (Get-FileHash $_.FullName -Algorithm SHA256).Hash.ToLower()
    "$hash  $($_.Name)"
} | Set-Content dist\SHA256SUMS.txt -Encoding ascii

# Limpeza: para os daemons e remove todo resíduo de build do projeto.
& .\gradlew.bat --stop | Out-Null
$residue = @('.gradle', '.kotlin', 'build', 'core\build', 'desktop\build', 'android\build', 'android\.cxx', 'ui\build')
foreach ($r in $residue) { if (Test-Path $r) { Remove-Item $r -Recurse -Force } }
Get-ChildItem -Recurse -Include 'hs_err_pid*.log', 'replay_pid*.log' -File | Remove-Item -Force

Write-Host "`n==> Pacotes em dist\:" -ForegroundColor Green
Get-ChildItem dist | Format-Table Name, @{ n = 'MB'; e = { [math]::Round($_.Length / 1MB, 1) } } -AutoSize
