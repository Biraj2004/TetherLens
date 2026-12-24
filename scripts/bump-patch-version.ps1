<#
.SYNOPSIS
    Dynamically computes and applies the next semantic patch (or minor/major) version across
    Gradle, Docs metadata, and Sitemap without hardcoding version numbers.
.USAGE
    .\scripts\bump-patch-version.ps1            # Computes next patch cleanly (dry-run preview unless -Apply is set)
    .\scripts\bump-patch-version.ps1 -Apply     # Applies next dynamic patch across files
    .\scripts\bump-patch-version.ps1 -Apply -Part minor
#>
param(
    [ValidateSet('patch', 'minor', 'major')]
    [string]$Part = 'patch',
    [switch]$Apply,
    [switch]$TagAndPush,
    [string]$Hint = 'UI craft, verification, and workflow improvements'
)

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
Push-Location $repoRoot

try {
    $gradlePath  = Join-Path $repoRoot 'app\build.gradle.kts'
    $indexPath   = Join-Path $repoRoot 'docs\index.html'
    $sitemapPath = Join-Path $repoRoot 'docs\sitemap.xml'

    $latestTagRaw = (git tag -l 'v*.*.*' --sort=-v:refname | Select-Object -First 1)
    $latestTagVer = if ($latestTagRaw) { [version]($latestTagRaw.TrimStart('v')) } else { [version]'0.0.0' }

    $gradleText = Get-Content -Raw $gradlePath
    $gradleVerStr = if ($gradleText -match 'versionName\s*=\s*"([^"]+)"') { $Matches[1] } else { '0.0.0' }
    $gradleVer = [version]$gradleVerStr

    $current = if ($latestTagVer -ge $gradleVer) { $latestTagVer } else { $gradleVer }

    switch ($Part) {
        'major' { $next = [version]::new($current.Major + 1, 0, 0) }
        'minor' { $next = [version]::new($current.Major, $current.Minor + 1, 0) }
        default { $next = [version]::new($current.Major, $current.Minor, $current.Build + 1) }
    }

    $nextVer = "$($next.Major).$($next.Minor).$($next.Build)"
    $nextTag = "v$nextVer"
    $nextCode = ($next.Major * 10000) + ($next.Minor * 100) + $next.Build
    $today = (Get-Date).ToUniversalTime().ToString('yyyy-MM-dd')

    Write-Host "[VERSION] Latest Tag   : $latestTagRaw" -ForegroundColor DarkGray
    Write-Host "[VERSION] Gradle File  : $gradleVerStr" -ForegroundColor DarkGray
    Write-Host "[VERSION] Computed Next: $nextTag (versionCode $nextCode)" -ForegroundColor Cyan

    if (-not $Apply) {
        Write-Host '[DRY-RUN] Pass -Apply to write updated metadata cleanly.' -ForegroundColor Yellow
        return
    }

    $gradleUpdated = $gradleText `
        -replace 'versionCode\s*=\s*\d+', "versionCode = $nextCode" `
        -replace 'versionName\s*=\s*"[^"]+"', "versionName = `"$nextVer`""
    Set-Content -Path $gradlePath -Value $gradleUpdated -NoNewline

    if (Test-Path $indexPath) {
        $indexUpdated = (Get-Content -Raw $indexPath) `
            -replace '"softwareVersion":\s*"\d+\.\d+\.\d+"', "`"softwareVersion`": `"$nextVer`"" `
            -replace '>v\d+\.\d+\.\d+</span>', ">$nextTag</span>" `
            -replace 'Latest Release \(v\d+\.\d+\.\d+\)', "Latest Release ($nextTag)"
        Set-Content -Path $indexPath -Value $indexUpdated -NoNewline
    }

    if (Test-Path $sitemapPath) {
        $sitemapUpdated = (Get-Content -Raw $sitemapPath) -replace '<lastmod>\d{4}-\d{2}-\d{2}</lastmod>', "<lastmod>$today</lastmod>"
        Set-Content -Path $sitemapPath -Value $sitemapUpdated -NoNewline
    }

    Write-Host "[APPLIED] Updated build.gradle.kts, docs/index.html, and docs/sitemap.xml to $nextTag." -ForegroundColor Green

    if ($TagAndPush) {
        git add -A
        git commit -m "chore(release): $nextTag - $Hint"
        git push origin main
        git tag -a $nextTag -m "TetherLens $nextTag - $Hint"
        git push origin $nextTag
        Write-Host "[RELEASED] Pushed main and tag $nextTag." -ForegroundColor Green
    }
}
finally {
    Pop-Location
}
