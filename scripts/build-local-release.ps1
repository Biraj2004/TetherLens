<#
.SYNOPSIS
    Stages all four local owner release artifacts dynamically into git-ignored local-builds/
    (universal.apk, release-unsigned.apk, debug.apk, and .aab + SHA256SUMS.txt).
    Reads versionName dynamically from app/build.gradle.kts with zero hardcoded version strings.
.USAGE
    .\scripts\build-local-release.ps1         # Stages current compiled artifacts (builds if missing)
    .\scripts\build-local-release.ps1 -Rebuild # Forces a fresh Gradle assembleDebug/Release/bundleRelease
#>
param(
    [switch]$Rebuild
)

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location $repoRoot

try {
    $gradleText = Get-Content -Raw (Join-Path $repoRoot 'app\build.gradle.kts')
    if ($gradleText -notmatch 'versionName\s*=\s*"([^"]+)"') {
        throw 'Could not parse versionName dynamically from app/build.gradle.kts'
    }
    $verTag = "v$($Matches[1])"

    $debugApk    = Join-Path $repoRoot 'app\build\outputs\apk\debug\app-debug.apk'
    $unsignedApk = Join-Path $repoRoot 'app\build\outputs\apk\release\app-release-unsigned.apk'
    $releaseAab  = Join-Path $repoRoot 'app\build\outputs\bundle\release\app-release.aab'

    if ($Rebuild -or -not ((Test-Path $debugApk) -and (Test-Path $unsignedApk) -and (Test-Path $releaseAab))) {
        Write-Host "[BUILD] Running Gradle assembleDebug assembleRelease bundleRelease for $verTag..." -ForegroundColor Cyan
        & (Join-Path $repoRoot 'gradlew.bat') assembleDebug assembleRelease bundleRelease --no-daemon --console=plain
        if ($LASTEXITCODE -ne 0) { throw "Gradle build failed with exit code $LASTEXITCODE" }
    }

    $outDir = Join-Path $repoRoot 'local-builds'
    New-Item -ItemType Directory -Force $outDir | Out-Null
    Get-ChildItem $outDir -File -ErrorAction SilentlyContinue | Remove-Item -Force

    $outDebug    = Join-Path $outDir "TetherLens-$verTag-debug.apk"
    $outUnsigned = Join-Path $outDir "TetherLens-$verTag-release-unsigned.apk"
    $outUniv     = Join-Path $outDir "TetherLens-$verTag-universal.apk"
    $outAab      = Join-Path $outDir "TetherLens-$verTag.aab"

    Copy-Item $debugApk    $outDebug    -Force
    Copy-Item $unsignedApk $outUnsigned -Force
    Copy-Item $releaseAab  $outAab      -Force

    # Sign local universal APK using configured release keystore env vars or ephemeral local test keystore
    $sdkRoot = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } elseif ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
    $btDir = Get-ChildItem (Join-Path $sdkRoot 'build-tools') | Sort-Object Name -Descending | Select-Object -First 1
    if (-not $btDir) { throw "Android SDK build-tools not found under $sdkRoot" }
    $apksigner = Join-Path $btDir.FullName 'apksigner.bat'

    if ($env:ANDROID_KEYSTORE_PATH -and (Test-Path $env:ANDROID_KEYSTORE_PATH)) {
        & $apksigner sign `
            --ks $env:ANDROID_KEYSTORE_PATH `
            --ks-key-alias $env:ANDROID_KEY_ALIAS `
            --ks-pass "pass:$($env:ANDROID_KEYSTORE_PASSWORD)" `
            --key-pass "pass:$($env:ANDROID_KEY_PASSWORD)" `
            --out $outUniv $outUnsigned
    } else {
        $tempKs = Join-Path $outDir '.ephemeral-local.jks'
        if (Test-Path $tempKs) { Remove-Item $tempKs -Force }
        $prevPref = $ErrorActionPreference
        $ErrorActionPreference = 'Continue'
        & keytool -genkeypair -keystore $tempKs -alias tetherlens -keyalg RSA -keysize 2048 -validity 3650 `
            -storepass tetherlens -keypass tetherlens -dname "CN=TetherLens Local, O=Biraj2004, C=IN" 2>$null
        $ktExit = $LASTEXITCODE
        $ErrorActionPreference = $prevPref
        if ($ktExit -ne 0) { throw "keytool failed with exit code $ktExit" }
        & $apksigner sign `
            --ks $tempKs `
            --ks-pass pass:tetherlens `
            --key-pass pass:tetherlens `
            --out $outUniv $outUnsigned
        Remove-Item $tempKs -Force -ErrorAction SilentlyContinue
    }
    if ($LASTEXITCODE -ne 0) { throw 'apksigner failed' }

    # Remove apksigner .idsig helper file from staged directory
    Get-ChildItem $outDir -Filter '*.idsig' | Remove-Item -Force -ErrorAction SilentlyContinue

    $hashes = Get-ChildItem $outDir -File | Sort-Object Name | ForEach-Object {
        $h = (Get-FileHash $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant()
        "$h  $($_.Name)"
    }
    Set-Content -Path (Join-Path $outDir 'SHA256SUMS.txt') -Value ($hashes -join "`n")

    Write-Host "[LOCAL READY] Staged 4 owner artifacts + SHA256SUMS.txt in local-builds/ for ${verTag}:" -ForegroundColor Green
    Get-ChildItem $outDir -File | Select-Object Name, Length | Format-Table -AutoSize
}
finally {
    Pop-Location
}
