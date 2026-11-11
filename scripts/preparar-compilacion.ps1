param(
    [switch]$SoloPruebas,
    [switch]$SoloCompilar,
    [switch]$Lint,
    [switch]$Limpiar,
    [string]$ApiBaseUrl = 'http://10.0.2.2:3000/api/v1'
)
$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
$tools = Join-Path $project '.tools'
$sdkCandidates = @()
if ($env:ANDROID_SDK_ROOT) { $sdkCandidates += $env:ANDROID_SDK_ROOT }
if ($env:ANDROID_HOME) { $sdkCandidates += $env:ANDROID_HOME }
if ($env:USERPROFILE) { $sdkCandidates += Join-Path $env:USERPROFILE 'AppData/Local/Android/Sdk' }
if ($env:LOCALAPPDATA) { $sdkCandidates += Join-Path $env:LOCALAPPDATA 'Android/Sdk' }
$sdkCandidates = @($sdkCandidates | Where-Object { $_ -and (Test-Path -LiteralPath $_) } | Select-Object -Unique)
$sdk = $sdkCandidates | Where-Object { Test-Path -LiteralPath (Join-Path $_ 'platforms/android-36/android.jar') } | Select-Object -First 1
if (!$sdk) { $sdk = $sdkCandidates | Select-Object -First 1 }
if (!$sdk) { $sdk = Join-Path $env:LOCALAPPDATA 'Android/Sdk' }
$archive = Join-Path $env:TEMP 'lectura-jdk17.zip'
$jdkDirectory = Join-Path $tools 'jdk17'
if (!(Test-Path -LiteralPath $jdkDirectory)) {
    if (!(Test-Path -LiteralPath $archive)) {
        & rtk proxy curl.exe -L --fail --connect-timeout 15 --max-time 300 -o $archive 'https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse'
        if ($LASTEXITCODE -ne 0) { throw 'No se pudo descargar JDK 17.' }
    }
    $metadataPath = Join-Path $env:TEMP 'lectura-jdk17-metadata.json'
    if (!(Test-Path -LiteralPath $metadataPath)) {
        & rtk proxy curl.exe -L --fail --connect-timeout 15 --max-time 30 -o $metadataPath 'https://api.adoptium.net/v3/assets/latest/17/hotspot?architecture=x64&image_type=jdk&os=windows'
        if ($LASTEXITCODE -ne 0) { throw 'No se pudo obtener el checksum de JDK 17.' }
    }
    $metadata = Get-Content -LiteralPath $metadataPath -Raw | ConvertFrom-Json
    $checksum = $metadata[0].binary.package.checksum
    if ((Get-FileHash -LiteralPath $archive -Algorithm SHA256).Hash.ToLowerInvariant() -ne $checksum) {
        throw 'Checksum de JDK 17 inválido.'
    }
    New-Item -ItemType Directory -Path $jdkDirectory -Force | Out-Null
    Expand-Archive -LiteralPath $archive -DestinationPath $jdkDirectory
}
$jdk = Get-ChildItem -LiteralPath $jdkDirectory -Directory | Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName 'bin/java.exe') } | Select-Object -First 1
if (!$jdk) { throw 'No se encontró JDK 17 en el archivo descargado.' }
$env:JAVA_HOME = $jdk.FullName
$env:ANDROID_HOME = $sdk
$env:PATH = (Join-Path $jdk.FullName 'bin') + ';' + $env:PATH
if (!$SoloPruebas -and !(Test-Path -LiteralPath (Join-Path $sdk 'platforms/android-36/android.jar'))) {
    & rtk proxy powershell -NoProfile -File (Join-Path $PSScriptRoot 'instalar-platform36.ps1')
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo preparar SDK 36.' }
}
Set-Location -LiteralPath $project
if ($Lint) {
    & rtk proxy .\gradlew.bat :app:lintDebug "-PlecturaApiBaseUrl=$ApiBaseUrl" --console=plain
} elseif ($SoloCompilar) {
    & rtk proxy .\gradlew.bat :app:assembleDebug :app:lintDebug "-PlecturaApiBaseUrl=$ApiBaseUrl" --console=plain
} elseif ($SoloPruebas) {
    & rtk proxy .\gradlew.bat :application:test :data:testDebugUnitTest :presentation:testDebugUnitTest --console=plain
} elseif ($Limpiar) {
    & rtk proxy .\gradlew.bat :app:clean :application:test :data:testDebugUnitTest :presentation:testDebugUnitTest :app:assembleDebug :app:lintDebug "-PlecturaApiBaseUrl=$ApiBaseUrl" --no-watch-fs --console=plain
} else {
    & rtk proxy .\gradlew.bat :application:test :data:testDebugUnitTest :presentation:testDebugUnitTest :app:assembleDebug :app:lintDebug "-PlecturaApiBaseUrl=$ApiBaseUrl" --console=plain
}
exit $LASTEXITCODE
