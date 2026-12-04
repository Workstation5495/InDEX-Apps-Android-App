param(
    [switch]$Install,
    [switch]$Run
)

$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$ClientDir = Join-Path $Root "client"
$BuildDir = Join-Path $ClientDir "build"
$GenDir = Join-Path $ClientDir "gen"
$ClassesDir = Join-Path $BuildDir "classes"
$DexDir = Join-Path $BuildDir "dex"

$SdkDir = "C:\Android\Sdk"
$BuildTools = Join-Path $SdkDir "build-tools\28.0.3"
$AndroidJar = Join-Path $SdkDir "platforms\android-19\android.jar"
$Aapt = Join-Path $BuildTools "aapt.exe"
$DxJar = Join-Path $BuildTools "lib\dx.jar"
$ZipAlign = Join-Path $BuildTools "zipalign.exe"
$ApkSignerJar = Join-Path $BuildTools "lib\apksigner.jar"
$Adb = Join-Path $SdkDir "platform-tools\adb.exe"

$Keystore = Join-Path $Root "debug.keystore"
$UnsignedApk = Join-Path $BuildDir "app-unsigned.apk"
$AlignedApk = Join-Path $BuildDir "app-aligned.apk"
$FinalApk = Join-Path $BuildDir "InDEX-Apps-26.0.1.apk"

if (Test-Path $BuildDir) { Remove-Item $BuildDir -Recurse -Force }
if (Test-Path $GenDir) { Remove-Item $GenDir -Recurse -Force }
New-Item -ItemType Directory -Force -Path $ClassesDir, $DexDir, $GenDir | Out-Null

if (-not (Test-Path $Keystore)) {
    Write-Host "[1/6] Generating debug keystore..." -ForegroundColor Cyan
    & keytool -genkeypair -v -keystore $Keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=InDEX Apps,O=InDEX,C=RU" | Out-Null
}

Write-Host "[2/6] Compiling resources (aapt)..." -ForegroundColor Cyan
& $Aapt package -f -m -J $GenDir -M (Join-Path $ClientDir "AndroidManifest.xml") -S (Join-Path $ClientDir "res") -I $AndroidJar
if ($LASTEXITCODE -ne 0) { throw "aapt resource compilation failed" }

Write-Host "[3/6] Compiling Java sources (javac)..." -ForegroundColor Cyan
$JavaFiles = @(Get-ChildItem -Path (Join-Path $ClientDir "src"), $GenDir -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
$SourcesList = Join-Path $BuildDir "sources.txt"
$JavaFiles | ForEach-Object { "`"$($_.Replace('\', '/'))`"" } | Set-Content -Path $SourcesList -Encoding ASCII
& javac -encoding UTF-8 -source 7 -target 7 -bootclasspath $AndroidJar -d $ClassesDir "@$SourcesList"
if ($LASTEXITCODE -ne 0) { throw "javac compilation failed" }

Write-Host "[4/6] Converting to DEX (dx)..." -ForegroundColor Cyan
$ClassesJar = Join-Path $BuildDir "classes.jar"
& jar cf $ClassesJar -C $ClassesDir .
if ($LASTEXITCODE -ne 0) { throw "jar packaging failed" }
$DexOut = Join-Path $DexDir "classes.dex"
& java -jar $DxJar --dex "--output=$DexOut" $ClassesJar
if ($LASTEXITCODE -ne 0) { throw "dx failed" }

Write-Host "[5/6] Packaging, aligning, and signing APK..." -ForegroundColor Cyan
$AssetsDir = Join-Path $ClientDir "assets"
if (Test-Path $AssetsDir) {
    & $Aapt package -f -M (Join-Path $ClientDir "AndroidManifest.xml") -S (Join-Path $ClientDir "res") -A $AssetsDir -I $AndroidJar -F $UnsignedApk $DexDir
} else {
    & $Aapt package -f -M (Join-Path $ClientDir "AndroidManifest.xml") -S (Join-Path $ClientDir "res") -I $AndroidJar -F $UnsignedApk $DexDir
}
if ($LASTEXITCODE -ne 0) { throw "aapt apk packaging failed" }

& $ZipAlign -f 4 $UnsignedApk $AlignedApk
if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }

& java -jar $ApkSignerJar sign --ks $Keystore --ks-pass pass:android --key-pass pass:android --out $FinalApk $AlignedApk
if ($LASTEXITCODE -ne 0) { throw "apksigner failed" }

Write-Host "Build succeeded: $FinalApk" -ForegroundColor Green

if ($Install -or $Run) {
    Write-Host "[6/6] Installing on device via adb..." -ForegroundColor Cyan
    & $Adb install -r $FinalApk
    if ($LASTEXITCODE -ne 0) { throw "adb install failed" }
    if ($Run) {
        & $Adb shell am start -n "com.indexapps.client/com.indexapps.store.MainActivity"
    }
}
