$ErrorActionPreference = 'Stop'
$project = Split-Path $PSScriptRoot -Parent
$sdk = Join-Path $env:LOCALAPPDATA 'Android/Sdk'
$destination = Join-Path $sdk 'platforms/android-36'
if (Test-Path -LiteralPath $destination) { Write-Output 'SDK 36 ya instalado.'; exit 0 }
$repositoryPath = Join-Path $env:TEMP 'lectura-repository.xml'
if (!(Test-Path -LiteralPath $repositoryPath)) {
    & rtk proxy curl.exe -L --fail --connect-timeout 15 --max-time 30 -o $repositoryPath 'https://dl.google.com/android/repository/repository2-3.xml'
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo obtener el catálogo de SDK.' }
}
[xml]$repository = Get-Content -LiteralPath $repositoryPath -Raw
$package = $repository.SelectSingleNode('//*[local-name()="remotePackage" and @path="platforms;android-36"]')
if (!$package) { throw 'No se encontró Platform 36 en el catálogo oficial.' }
$archiveNode = $package.SelectSingleNode('.//*[local-name()="archive"]')
$url = $archiveNode.SelectSingleNode('.//*[local-name()="url"]').InnerText
$checksum = $archiveNode.SelectSingleNode('.//*[local-name()="checksum"]').InnerText
$archive = Join-Path $env:TEMP 'lectura-platform36.zip'
if (!(Test-Path -LiteralPath $archive) -or (Get-FileHash -LiteralPath $archive -Algorithm SHA1).Hash.ToLowerInvariant() -ne $checksum.ToLowerInvariant()) {
    & rtk proxy curl.exe -L --fail --connect-timeout 15 --max-time 180 -o $archive ('https://dl.google.com/android/repository/' + $url)
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo descargar SDK 36.' }
}
if ((Get-FileHash -LiteralPath $archive -Algorithm SHA1).Hash.ToLowerInvariant() -ne $checksum.ToLowerInvariant()) {
    throw 'Checksum de SDK 36 inválido.'
}
$extraction = Join-Path $project '.tools/platform36'
New-Item -ItemType Directory -Path $extraction -Force | Out-Null
Expand-Archive -LiteralPath $archive -DestinationPath $extraction -Force
$platform = Get-ChildItem -LiteralPath $extraction -Directory | Where-Object { Test-Path -LiteralPath (Join-Path $_.FullName 'android.jar') } | Select-Object -First 1
if (!$platform) { throw 'El paquete no contiene android.jar.' }
New-Item -ItemType Directory -Path $destination -Force | Out-Null
Copy-Item -Path (Join-Path $platform.FullName '*') -Destination $destination -Recurse
Write-Output 'SDK Platform 36 instalado y checksum verificado.'
