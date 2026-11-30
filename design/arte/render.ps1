param([string]$Svg, [int]$Width, [int]$Height, [string]$Png)
# Renderiza un SVG a PNG transparente con Edge sin ventana.
$edge = "${env:ProgramFiles(x86)}\Microsoft\Edge\Application\msedge.exe"
$dir = Split-Path $Svg
$html = Join-Path $dir ([IO.Path]::GetFileNameWithoutExtension($Svg) + '.render.html')
$svgText = Get-Content -Raw -Encoding UTF8 $Svg
$doc = "<!doctype html><html><head><meta charset='utf-8'><style>html,body{margin:0;background:transparent;overflow:hidden}svg{display:block;width:${Width}px;height:${Height}px}</style></head><body>$svgText</body></html>"
[IO.File]::WriteAllText($html, $doc, (New-Object Text.UTF8Encoding($false)))
if (Test-Path $Png) { Remove-Item $Png }
& $edge --headless=new --disable-gpu --hide-scrollbars --default-background-color=00000000 --force-device-scale-factor=1 "--window-size=$Width,$Height" "--screenshot=$Png" ("file:///" + ($html -replace '\\','/')) 2>$null | Out-Null
for ($i = 0; $i -lt 30 -and -not (Test-Path $Png); $i++) { Start-Sleep -Milliseconds 300 }
if (Test-Path $Png) { "ok $Png" } else { throw "no se generó $Png" }
