<# :
@echo off
setlocal EnableDelayedExpansion
title USB Tethering Universal Fix ^& Recovery - by Biraj2004
cd /d "%~dp0"

:: =======================================================================================================
:: GitHub      : https://github.com/Biraj2004
:: Developer   : Biraj
:: Description : Universal, rule-based Windows USB Tethering diagnostic and recovery utility for ALL
::                phones (Android RNDIS, Android CDC-NCM, Vivo, OPPO, Realme, OnePlus, Samsung, Xiaomi,
::                Pixel, Motorola, and Apple iPhone) without requiring Developer Options or ADB.
::                - Rule 1 (Services): Ensures PlugPlay, DeviceInstall, DsmSvc, Dhcp, NlaSvc, netprofm, nsi
::                  are enabled and running so Windows PnP and DHCP never silently stall.
::                - Rule 2 (USB Power): Disables USB Selective Suspend (AC & DC) to prevent port drops.
::                - Rule 3 (Bus Health): Cleans stale VID_0000 descriptor failures and rescans PnP hubs.
::                - Rule 4 (Driver Rules): Auto-binds inbox RNDIS drivers (wceisvista/rndiscmp/netrndis) and
::                  detects Win10 CDC-NCM (Class_02&SubClass_0D) or vendor (Apple/Samsung) driver gaps.
::                - Rule 5 (Adapter & IP): Enables disabled tethering NICs, renews DHCP leases, pings the
::                  gateway to verify live routing, and warns if VPN Network Lock is active.
::                - Optional ADB Fallback: Only used if a phone's own OS refuses to leave MTP/Charging mode
::                  and USB Debugging is already authorized (never required for compliant phones).
::                - Re-running this script is SAFE: 100% idempotent, never bricks devices or alters user data.
:: =======================================================================================================

:: Read-only status and help commands can run without elevation or confirmation gate
if /i "%~1"=="--status" goto :LAUNCH_PS
if /i "%~1"=="-s" goto :LAUNCH_PS
if /i "%~1"=="--help" goto :LAUNCH_PS
if /i "%~1"=="-h" goto :LAUNCH_PS
if /i "%~1"=="/?" goto :LAUNCH_PS
if /i "%~1"=="--adb" goto :LAUNCH_PS

:: Skip confirmation prompt if already re-launched with --confirmed after UAC elevation
if /i "%~1"=="--confirmed" goto :CHECK_ELEVATION
if /i "%~1"=="-y" goto :CHECK_ELEVATION
if /i "%~1"=="--yes" goto :CHECK_ELEVATION

echo =======================================================================================================
echo                       USB TETHERING UNIVERSAL FIX ^& RECOVERY ENGINE
echo                       Developed by : Biraj
echo                       GitHub       : https://github.com/Biraj2004
echo =======================================================================================================
echo.
echo [INFO] Working Folder   : %CD%
echo [INFO] Target Scope     : Universal Windows USB stack, RNDIS/CDC-NCM/Apple drivers ^& DHCP adapters
echo [INFO] Default Mode     : Rule-based Windows repair (works WITHOUT ADB / Developer Options)
echo [INFO] Re-run Safety    : 100%% idempotent; skips services/settings already in healthy state
echo.
echo =======================================================================================================
echo  WARNING: Proceeding may request Administrator (UAC) rights to start PnP/Network services, adjust
echo  USB Selective Suspend, rescan/repair USB tethering drivers, and enable/renew tethering adapters.
echo =======================================================================================================
echo.
set "CONFIRM="
set /p CONFIRM=Type Y and press Enter to proceed, or N to cancel : 

if /i "%CONFIRM%"=="Y" goto :CHECK_ELEVATION
if /i "%CONFIRM%"=="YES" goto :CHECK_ELEVATION

echo.
echo [CANCELLED] No system settings or devices were modified. Exiting safely.
echo.
pause
endlocal
exit /b 0

:CHECK_ELEVATION
net session >nul 2>&1
if %errorlevel% equ 0 goto :LAUNCH_PS

echo.
echo [INFO] Administrative privileges are required for PnP device repair and adapter recovery.
echo [INFO] Requesting User Account Control (UAC) elevation...
echo.
set "FORWARD_ARG=%~1"
if "%FORWARD_ARG%"=="" set "FORWARD_ARG=--confirmed"
powershell -NoProfile -NoLogo -ExecutionPolicy Bypass -Command "try { Start-Process -FilePath cmd.exe -ArgumentList '/c \"\"%~f0\" %FORWARD_ARG%\"' -Verb RunAs -ErrorAction Stop } catch { Write-Host '[ERROR] Administrator elevation was denied or failed.' -ForegroundColor Red; Write-Host '[INFO] Please right-click this script and select \"Run as administrator\".' -ForegroundColor Yellow; Start-Sleep -Seconds 4; exit 1 }"
exit /b

:LAUNCH_PS
echo.
echo [PROCESSING] Launching PowerShell engine...
echo =======================================================================================================

where powershell >nul 2>&1
if errorlevel 1 (
    echo [ERROR] PowerShell was not found on this system. Cannot continue.
    echo.
    pause
    exit /b 1
)

powershell -NoProfile -NoLogo -ExecutionPolicy Bypass -Command "& ([scriptblock]::Create([System.IO.File]::ReadAllText('%~f0')))" %*
set "PS_EXIT=!ERRORLEVEL!"

echo -------------------------------------------------------------------------------------------------------
echo =======================================================================================================
echo [FINISHED] Script execution finished. GitHub: https://github.com/Biraj2004
echo =======================================================================================================
if "%~1"=="" pause
if /i "%~1"=="--confirmed" pause
endlocal
exit /b !PS_EXIT!
#>

$ErrorActionPreference = 'Stop'
$Host.UI.RawUI.WindowTitle = 'USB Tethering Universal Fix & Recovery - by Biraj2004'

$dividerHeavy = '=' * 103
$dividerLight = '-' * 103

$script:grandFixed   = 0
$script:grandSkipped = 0
$script:grandErrors  = 0

$script:PowerSubUsb = '2a737441-1930-4402-8d77-b2bebba308a3'
$script:PowerUsbSS  = '48e6b7a6-50f5-4782-a5d4-53bb8f07e226'

# Known phone / USB tethering Vendor IDs (Vivo, OPPO/Realme/OnePlus, Google, Samsung, Xiaomi, MTK, QCOM, Apple, Huawei, Motorola, HTC)
$script:PhoneVidRegex = 'VID_2D95|VID_22D9|VID_18D1|VID_04E8|VID_2717|VID_2A70|VID_0E8D|VID_05C6|VID_05AC|VID_12D1|VID_22B8|VID_0BB4'

# -----------------------------------------------------------------------------
# Helper: Check Administrator Rights
# -----------------------------------------------------------------------------
function Test-IsAdmin {
    try {
        $id = [Security.Principal.WindowsIdentity]::GetCurrent()
        $p  = New-Object Security.Principal.WindowsPrincipal($id)
        return $p.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
    } catch {
        return $false
    }
}

# -----------------------------------------------------------------------------
# Helper: Locate Optional ADB Executable
# -----------------------------------------------------------------------------
function Find-AdbPath {
    $cmd = Get-Command adb.exe -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }

    $candidates = @(
        'C:\adb\adb.exe',
        "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe",
        'C:\platform-tools\adb.exe'
    )
    foreach ($c in $candidates) {
        if (Test-Path $c) { return $c }
    }
    return $null
}

# -----------------------------------------------------------------------------
# Helper: Query USB Selective Suspend State
# -----------------------------------------------------------------------------
function Get-UsbSelectiveSuspendState {
    $state = [PSCustomObject]@{ AC = 'Unknown'; DC = 'Unknown' }
    try {
        $raw = powercfg /q SCHEME_CURRENT $script:PowerSubUsb $script:PowerUsbSS 2>&1 | Out-String
        if ($raw -match 'Current AC Power Setting Index:\s*0x([0-9a-fA-F]+)') {
            $state.AC = if ([int]("0x$($matches[1])") -eq 0) { 'Disabled' } else { 'Enabled' }
        }
        if ($raw -match 'Current DC Power Setting Index:\s*0x([0-9a-fA-F]+)') {
            $state.DC = if ([int]("0x$($matches[1])") -eq 0) { 'Disabled' } else { 'Enabled' }
        }
    } catch {}
    return $state
}

# -----------------------------------------------------------------------------
# Helper: Classify Any Connected Phone / Tethering USB Device by USB Rules
# -----------------------------------------------------------------------------
function Get-PhoneUsbDevices {
    $devices = @()
    try {
        $raw = @(Get-PnpDevice -PresentOnly -ErrorAction SilentlyContinue | Where-Object {
            $_.InstanceId -match $script:PhoneVidRegex -or
            $_.FriendlyName -match 'RNDIS|NCM|Tether|MTP|Android|ADB|Apple Mobile|X200T|OPPO|Realme|OnePlus|Pixel|Samsung' -or
            ($_.Class -eq 'Net' -and $_.InstanceId -match '^USB\\') -or
            ($_.Class -eq 'Unknown' -and $_.InstanceId -match '^USB\\')
        } | Where-Object {
            # Exclude unrelated Bluetooth/Wi-Fi USB dongles
            $_.InstanceId -notmatch 'VID_3625|VID_13D3|VID_2357'
        })

        foreach ($d in $raw) {
            $hwIds = @()
            $compatIds = @()
            try {
                $hwIds = @((Get-PnpDeviceProperty -InstanceId $d.InstanceId -KeyName 'DEVPKEY_Device_HardwareIds' -ErrorAction SilentlyContinue).Data)
                $compatIds = @((Get-PnpDeviceProperty -InstanceId $d.InstanceId -KeyName 'DEVPKEY_Device_CompatibleIds' -ErrorAction SilentlyContinue).Data)
            } catch {}

            $allIds = (($hwIds + $compatIds) -join ' ')
            $role = 'Other'
            if ($allIds -match 'Class_E0&SubClass_01&Prot_03|Class_EF&SubClass_04&Prot_01|MS_COMP_RNDIS') {
                $role = 'RNDIS Tethering'
            } elseif ($allIds -match 'Class_02&SubClass_0[Dd]|MS_COMP_WINNCM') {
                $role = 'CDC-NCM Tethering'
            } elseif ($d.InstanceId -match 'VID_05AC' -and ($d.Class -eq 'Net' -or $d.FriendlyName -match 'Ethernet')) {
                $role = 'Apple USB Tethering'
            } elseif ($allIds -match 'MS_COMP_MTP|Class_06&SubClass_01') {
                $role = 'MTP File Transfer'
            } elseif ($allIds -match 'Class_08&SubClass_06') {
                $role = 'Virtual CD-ROM / Mass Storage'
            } elseif ($allIds -match 'MS_COMP_WINUSB|Class_FF&SubClass_42') {
                $role = 'ADB / WinUSB'
            } elseif ($allIds -match 'COMPOSITE') {
                $role = 'USB Composite Parent'
            }

            $devices += [PSCustomObject]@{
                Status       = $d.Status
                Problem      = $d.Problem
                Class        = $d.Class
                FriendlyName = $d.FriendlyName
                Role         = $role
                InstanceId   = $d.InstanceId
                HardwareIds  = ($hwIds -join '; ')
                CompatIds    = ($compatIds -join '; ')
            }
        }
    } catch {}
    return $devices
}

function Get-TetheringNetAdapters {
    $adapters = @()
    try {
        $raw = @(Get-NetAdapter -IncludeHidden -ErrorAction SilentlyContinue | Where-Object {
            $_.InterfaceDescription -match 'RNDIS|Remote NDIS|UsbNcm|NCM|Mobile|Android|Tether|Vivo|OPPO|Samsung|Apple Mobile Device Ethernet'
        })
        foreach ($a in $raw) {
            $ip = '-'
            $gw = '-'
            try {
                $ipObj = Get-NetIPAddress -InterfaceIndex $a.ifIndex -AddressFamily IPv4 -ErrorAction SilentlyContinue | Select-Object -First 1
                if ($ipObj) { $ip = $ipObj.IPAddress }
                $rtObj = Get-NetRoute -InterfaceIndex $a.ifIndex -DestinationPrefix '0.0.0.0/0' -ErrorAction SilentlyContinue | Select-Object -First 1
                if ($rtObj -and $rtObj.NextHop -and $rtObj.NextHop -ne '0.0.0.0') { $gw = $rtObj.NextHop }
            } catch {}

            $adapters += [PSCustomObject]@{
                Name        = $a.Name
                Description = $a.InterfaceDescription
                Status      = $a.Status
                AdminStatus = $a.AdminStatus
                ifIndex     = $a.ifIndex
                IPAddress   = $ip
                Gateway     = $gw
            }
        }
    } catch {}
    return $adapters
}

# -----------------------------------------------------------------------------
# Render Status Dashboard
# -----------------------------------------------------------------------------
function Render-Dashboard {
    Write-Host $dividerLight -ForegroundColor Gray
    Write-Host ' REAL-TIME USB TETHERING & PHONE DIAGNOSTIC DASHBOARD' -ForegroundColor Cyan
    Write-Host $dividerLight -ForegroundColor Gray

    $isAdmin = Test-IsAdmin
    Write-Host (' [INFO] Session Mode       : ' + $(if ($isAdmin) { 'Administrator (Elevated)' } else { 'Standard User (Read-Only)' })) -ForegroundColor $(if ($isAdmin) { 'Green' } else { 'Yellow' })

    $usbPower = Get-UsbSelectiveSuspendState
    Write-Host (" [INFO] USB Select Suspend : AC=$($usbPower.AC) | DC=$($usbPower.DC)") -ForegroundColor $(if ($usbPower.AC -eq 'Disabled' -and $usbPower.DC -eq 'Disabled') { 'Green' } else { 'Yellow' })

    $svcNames = @('PlugPlay', 'DeviceInstall', 'DsmSvc', 'Dhcp', 'NlaSvc', 'netprofm', 'nsi')
    $svcLine = @()
    foreach ($s in $svcNames) {
        $st = (Get-Service -Name $s -ErrorAction SilentlyContinue).Status
        $svcLine += "${s}=${st}"
    }
    Write-Host (' [INFO] Windows Services   : ' + ($svcLine -join ', ')) -ForegroundColor White

    $vpnRunning = @(Get-Process -ErrorAction SilentlyContinue | Where-Object { $_.ProcessName -match 'ExpressVPN|hypomux' }).ProcessName | Select-Object -Unique
    if ($vpnRunning) {
        Write-Host (' [INFO] Network Software   : ' + ($vpnRunning -join ', ') + ' (Note: VPN Network Lock can block new USB NICs)') -ForegroundColor Yellow
    }

    Write-Host ''
    Write-Host ' --- Connected Phone / Tethering USB Devices ---' -ForegroundColor Magenta
    $usbDevs = Get-PhoneUsbDevices
    if ($usbDevs.Count -eq 0) {
        Write-Host '   [SKIP] No phone or USB tethering device currently detected over USB.' -ForegroundColor DarkGray
    } else {
        $usbDevs | Format-Table -Property Status, Role, Class, FriendlyName, Problem, InstanceId -AutoSize | Out-String | Write-Host -ForegroundColor White
    }

    Write-Host ' --- USB Tethering Network Adapters ---' -ForegroundColor Magenta
    $netDevs = Get-TetheringNetAdapters
    if ($netDevs.Count -eq 0) {
        Write-Host '   [WARNING] No RNDIS / CDC-NCM / Apple USB network adapter found in Windows yet.' -ForegroundColor Yellow
    } else {
        $netDevs | Format-Table -Property Name, Status, AdminStatus, IPAddress, Gateway, Description -AutoSize | Out-String | Write-Host -ForegroundColor Green
    }

    $hasTetherUsb = @($usbDevs | Where-Object { $_.Role -match 'Tethering' }).Count -gt 0
    $hasMtpOnly   = @($usbDevs | Where-Object { $_.Role -match 'MTP|Virtual CD-ROM' }).Count -gt 0
    if ($hasMtpOnly -and -not $hasTetherUsb -and $netDevs.Count -eq 0) {
        Write-Host ' [DIAGNOSIS] Phone is advertising ONLY MTP / Mass Storage on the USB wire (no RNDIS/NCM interface).' -ForegroundColor Yellow
        Write-Host '             Windows USB tethering drivers are ready; waiting on phone to switch USB mode.' -ForegroundColor White
    }
    Write-Host $dividerLight -ForegroundColor Gray
}

# -----------------------------------------------------------------------------
# Rule 1: Ensure Required Windows Services Are Enabled & Running
# -----------------------------------------------------------------------------
function Ensure-RequiredServices {
    Write-Host ' [RULE 1] Verifying Windows PnP, Device Install & DHCP services...' -ForegroundColor Cyan
    foreach ($svcName in @('PlugPlay', 'DeviceInstall', 'DsmSvc', 'Dhcp', 'NlaSvc', 'netprofm', 'nsi')) {
        try {
            $svc = Get-Service -Name $svcName -ErrorAction Stop
            if ($svc.StartType -eq 'Disabled') {
                Set-Service -Name $svcName -StartupType Manual -ErrorAction Stop
                Write-Host "   [FIXED]   Changed '$svcName' StartType from Disabled to Manual." -ForegroundColor Green
                $script:grandFixed++
            }
            if ($svc.Status -ne 'Running') {
                Start-Service -Name $svcName -ErrorAction Stop
                Write-Host "   [FIXED]   Started service '$svcName'." -ForegroundColor Green
                $script:grandFixed++
            } else {
                Write-Host "   [SKIP]    Service '$svcName' is running." -ForegroundColor DarkGray
                $script:grandSkipped++
            }
        } catch {
            Write-Host "   [ERROR]   Could not configure/start '$svcName': $_" -ForegroundColor Red
            $script:grandErrors++
        }
    }
}

# -----------------------------------------------------------------------------
# Rule 2: Disable USB Selective Suspend Safely
# -----------------------------------------------------------------------------
function Disable-UsbSelectiveSuspend {
    Write-Host ' [RULE 2] Checking USB Selective Suspend power setting...' -ForegroundColor Cyan
    $cur = Get-UsbSelectiveSuspendState
    if ($cur.AC -eq 'Disabled' -and $cur.DC -eq 'Disabled') {
        Write-Host '   [SKIP]    USB Selective Suspend is already disabled on AC & DC.' -ForegroundColor DarkGray
        $script:grandSkipped++
        return
    }
    try {
        powercfg /setacvalueindex SCHEME_CURRENT $script:PowerSubUsb $script:PowerUsbSS 0 | Out-Null
        powercfg /setdcvalueindex SCHEME_CURRENT $script:PowerSubUsb $script:PowerUsbSS 0 | Out-Null
        powercfg /setactive SCHEME_CURRENT | Out-Null
        Write-Host '   [FIXED]   Disabled USB Selective Suspend (AC & DC) to prevent port sleep drops.' -ForegroundColor Green
        $script:grandFixed++
    } catch {
        Write-Host "   [ERROR]   Failed to update power settings: $_" -ForegroundColor Red
        $script:grandErrors++
    }
}

function Restore-UsbSelectiveSuspend {
    Write-Host ' [PROCESSING] Restoring USB Selective Suspend to Enabled...' -ForegroundColor Cyan
    try {
        powercfg /setacvalueindex SCHEME_CURRENT $script:PowerSubUsb $script:PowerUsbSS 1 | Out-Null
        powercfg /setdcvalueindex SCHEME_CURRENT $script:PowerSubUsb $script:PowerUsbSS 1 | Out-Null
        powercfg /setactive SCHEME_CURRENT | Out-Null
        Write-Host '   [FIXED]   Restored USB Selective Suspend to Enabled (AC & DC).' -ForegroundColor Green
        $script:grandFixed++
    } catch {
        Write-Host "   [ERROR]   Failed to restore power settings: $_" -ForegroundColor Red
        $script:grandErrors++
    }
}

# -----------------------------------------------------------------------------
# Rule 3: Clean Stale VID_0000 Failures & Rescan PnP Bus
# -----------------------------------------------------------------------------
function Repair-UsbStackAndRescan {
    Write-Host ' [RULE 3] Cleaning stale VID_0000 descriptor failures & rescanning USB bus...' -ForegroundColor Cyan
    try {
        $phantoms = @(Get-PnpDevice -ErrorAction SilentlyContinue | Where-Object {
            -not $_.Present -and $_.InstanceId -match '^USB\\VID_0000'
        })
        if ($phantoms.Count -eq 0) {
            Write-Host '   [SKIP]    No stale VID_0000 phantom USB nodes found.' -ForegroundColor DarkGray
            $script:grandSkipped++
        } else {
            foreach ($ph in $phantoms) {
                try {
                    pnputil /remove-device "$($ph.InstanceId)" | Out-Null
                    Write-Host "   [FIXED]   Removed stale phantom node $($ph.InstanceId)." -ForegroundColor Green
                    $script:grandFixed++
                } catch {
                    Write-Host "   [ERROR]   Failed removing $($ph.InstanceId): $_" -ForegroundColor Red
                    $script:grandErrors++
                }
            }
        }
    } catch {
        Write-Host "   [ERROR]   Error enumerating phantom USB devices: $_" -ForegroundColor Red
        $script:grandErrors++
    }

    try {
        Write-Host '   [INFO]    Triggering Plug & Play hardware rescan...' -ForegroundColor White
        pnputil /scan-devices | Out-Null
        Write-Host '   [SUCCESS] PnP rescan completed.' -ForegroundColor Green
    } catch {
        Write-Host "   [ERROR]   pnputil /scan-devices failed: $_" -ForegroundColor Red
        $script:grandErrors++
    }
}

# -----------------------------------------------------------------------------
# Rule 4 & 5: Universal Driver Binding, Adapter Enable, DHCP Renew & Gateway Ping
# -----------------------------------------------------------------------------
function Repair-TetheringDriversAndAdapters {
    Write-Host ' [RULE 4] Inspecting RNDIS / CDC-NCM / Apple tethering drivers (No ADB needed)...' -ForegroundColor Cyan

    $usbDevs = Get-PhoneUsbDevices
    $broken = @($usbDevs | Where-Object { ($_.Status -ne 'OK') -or ($_.Role -match 'Tethering' -and $_.Class -ne 'Net') })

    if ($broken.Count -gt 0) {
        foreach ($b in $broken) {
            Write-Host "   [INFO]    Found device needing driver check: $($b.FriendlyName) [$($b.InstanceId)] ($($b.Role), Problem=$($b.Problem))" -ForegroundColor Yellow
            $allIds = "$($b.HardwareIds) $($b.CompatIds)"
            if ($allIds -match 'Class_E0&SubClass_01&Prot_03|Class_EF&SubClass_04&Prot_01|MS_COMP_RNDIS') {
                foreach ($inf in @('C:\Windows\INF\wceisvista.inf', 'C:\Windows\INF\rndiscmp.inf', 'C:\Windows\INF\netrndis.inf')) {
                    if (Test-Path $inf) {
                        try { pnputil /add-driver "$inf" /install | Out-Null } catch {}
                    }
                }
                try {
                    pnputil /scan-devices | Out-Null
                    pnputil /restart-device "$($b.InstanceId)" | Out-Null
                    Write-Host "   [FIXED]   Re-applied inbox RNDIS driver & restarted $($b.InstanceId)." -ForegroundColor Green
                    $script:grandFixed++
                } catch {
                    Write-Host "   [ERROR]   Driver bind failed for $($b.InstanceId): $_" -ForegroundColor Red
                    $script:grandErrors++
                }
            } elseif ($allIds -match 'MS_COMP_WINNCM') {
                if (Test-Path 'C:\Windows\INF\usbncm.inf') {
                    try {
                        pnputil /add-driver 'C:\Windows\INF\usbncm.inf' /install | Out-Null
                        pnputil /scan-devices | Out-Null
                        Write-Host "   [FIXED]   Applied inbox UsbNcm driver to $($b.InstanceId)." -ForegroundColor Green
                        $script:grandFixed++
                    } catch {
                        Write-Host "   [ERROR]   UsbNcm driver install failed: $_" -ForegroundColor Red
                        $script:grandErrors++
                    }
                }
            } elseif ($allIds -match 'Class_02&SubClass_0[Dd]') {
                Write-Host '   [WARNING] Phone presented a generic CDC-NCM interface (USB\Class_02&SubClass_0D).' -ForegroundColor Yellow
                Write-Host '             Windows 10 Build 19045 leaves generic CDC-NCM unmatched in usbncm.inf.' -ForegroundColor White
                Write-Host '             In Device Manager -> right-click this device -> Update driver -> Browse my computer' -ForegroundColor White
                Write-Host '             -> Let me pick -> Network adapters -> Microsoft -> UsbNcm Host Device.' -ForegroundColor White
                try { Start-Process 'devmgmt.msc' } catch {}
            }
        }
    } else {
        Write-Host '   [SKIP]    No unrecognized or broken RNDIS/NCM PnP devices waiting for driver binding.' -ForegroundColor DarkGray
        $script:grandSkipped++
    }

    Write-Host ' [RULE 5] Checking tethering network adapters, DHCP IPv4 & gateway reachability...' -ForegroundColor Cyan
    $netDevs = Get-TetheringNetAdapters
    if ($netDevs.Count -eq 0) {
        Write-Host '   [SKIP]    No tethering network adapter present yet to enable/renew.' -ForegroundColor DarkGray
        $script:grandSkipped++
        return
    }

    foreach ($a in $netDevs) {
        try {
            if ($a.AdminStatus -ne 'Up') {
                Enable-NetAdapter -Name $a.Name -Confirm:$false -ErrorAction Stop
                Start-Sleep -Seconds 2
                Write-Host "   [FIXED]   Enabled network adapter '$($a.Name)'." -ForegroundColor Green
                $script:grandFixed++
            }
            if ($a.IPAddress -eq '-' -or $a.IPAddress -like '169.254.*') {
                Write-Host "   [INFO]    Renewing DHCP IPv4 lease on '$($a.Name)'..." -ForegroundColor White
                ipconfig /renew "$($a.Name)" | Out-Null
                Start-Sleep -Seconds 2
            }
            $refreshed = Get-NetIPAddress -InterfaceIndex $a.ifIndex -AddressFamily IPv4 -ErrorAction SilentlyContinue | Select-Object -First 1
            $gwObj     = Get-NetRoute -InterfaceIndex $a.ifIndex -DestinationPrefix '0.0.0.0/0' -ErrorAction SilentlyContinue | Select-Object -First 1
            if ($refreshed -and $refreshed.IPAddress -notlike '169.254.*') {
                $gwText = if ($gwObj -and $gwObj.NextHop -ne '0.0.0.0') { $gwObj.NextHop } else { 'unknown' }
                Write-Host "   [SUCCESS] Adapter '$($a.Name)' is UP (IP $($refreshed.IPAddress), Gateway $gwText)." -ForegroundColor Green
                if ($gwText -ne 'unknown') {
                    $pingOk = Test-Connection -ComputerName $gwText -Count 1 -Quiet -ErrorAction SilentlyContinue
                    if ($pingOk) {
                        Write-Host "   [SUCCESS] Phone gateway $gwText is reachable." -ForegroundColor Green
                    } else {
                        Write-Host "   [WARNING] Gateway $gwText did not reply to ICMP ping (check VPN Network Lock)." -ForegroundColor Yellow
                    }
                }
                $script:grandSkipped++
            } else {
                Write-Host "   [WARNING] Adapter '$($a.Name)' is enabled, waiting for phone DHCP lease (ensure Mobile Data is ON)." -ForegroundColor Yellow
            }
        } catch {
            Write-Host "   [ERROR]   Failed configuring adapter '$($a.Name)': $_" -ForegroundColor Red
            $script:grandErrors++
        }
    }
}

# -----------------------------------------------------------------------------
# Soft-Restart Phone USB Composite Parent
# -----------------------------------------------------------------------------
function Restart-PhoneUsbNode {
    Write-Host ' [PROCESSING] Looking for connected phone USB Composite parent to soft-restart...' -ForegroundColor Cyan
    $parents = @(Get-PnpDevice -PresentOnly -ErrorAction SilentlyContinue | Where-Object {
        $_.InstanceId -match $script:PhoneVidRegex -and $_.InstanceId -notmatch '&MI_'
    })
    if ($parents.Count -eq 0) {
        Write-Host '   [SKIP]    No connected phone USB parent found to restart.' -ForegroundColor DarkGray
        $script:grandSkipped++
        return
    }
    foreach ($p in $parents) {
        try {
            Write-Host "   [INFO]    Soft-restarting $($p.InstanceId)..." -ForegroundColor White
            pnputil /restart-device "$($p.InstanceId)" | Out-Null
            Start-Sleep -Seconds 2
            Write-Host "   [FIXED]   Soft-restarted $($p.InstanceId)." -ForegroundColor Green
            $script:grandFixed++
        } catch {
            Write-Host "   [ERROR]   Could not restart $($p.InstanceId): $_" -ForegroundColor Red
            $script:grandErrors++
        }
    }
}

# -----------------------------------------------------------------------------
# Optional Fallback: Safe Interactive ADB-Assisted USB Inspection & Mode Switch
# (Only runs when phone already has USB Debugging authorized; never alters firmware/NVRAM)
# -----------------------------------------------------------------------------
function Invoke-AdbUsbTetherSwitch {
    param([switch]$Interactive)

    Write-Host ' [OPTIONAL] Checking for an ADB-authorized phone (USB Debugging)...' -ForegroundColor Cyan
    Write-Host '   [SAFETY] Read-only inspection + volatile runtime USB gadget switch only (zero firmware writes; unplug/reboot resets cleanly).' -ForegroundColor DarkGray

    $adb = Find-AdbPath
    if (-not $adb) {
        Write-Host '   [SKIP]    adb.exe not found on PATH or standard SDK folders; skipping optional ADB mode.' -ForegroundColor DarkGray
        Write-Host '   [TIP]     Windows rules work without ADB. To install ADB safely: winget install Google.PlatformTools' -ForegroundColor DarkGray
        $script:grandSkipped++
        return $false
    }

    try {
        $out = (& $adb devices -l 2>&1 | Out-String)
        $lines = @($out -split "`r?`n" | Where-Object { $_ -match '\S+\s+device\b' })
        if ($lines.Count -eq 0) {
            if ($out -match 'unauthorized') {
                Write-Host '   [WARNING] Phone detected as UNAUTHORIZED. Check your phone screen and tap "Allow USB debugging".' -ForegroundColor Yellow
            } else {
                Write-Host '   [SKIP]    No ADB-authorized phone detected (optional: only needed if OEM UI ignores USB tethering).' -ForegroundColor DarkGray
            }
            $script:grandSkipped++
            return $false
        }

        $model = (& $adb shell getprop ro.product.model 2>&1 | Out-String).Trim()
        $brand = (& $adb shell getprop ro.product.manufacturer 2>&1 | Out-String).Trim()
        $rel   = (& $adb shell getprop ro.build.version.release 2>&1 | Out-String).Trim()
        $curFn = (& $adb shell svc usb getFunctions 2>&1 | Out-String).Trim()
        $fnLabel = if ($curFn) { $curFn } else { 'charging (none)' }

        Write-Host "   [DEVICE]  $brand $model (Android $rel)" -ForegroundColor White
        Write-Host "   [STATE]   Current phone USB gadget function: $fnLabel" -ForegroundColor White

        if ($Interactive) {
            Write-Host ''
            Write-Host '   ADB ASSISTANT OPTIONS (Zero persistence; reverts cleanly on unplug or reboot):' -ForegroundColor Yellow
            Write-Host '     [A] Request USB Tethering (RNDIS, with CDC-NCM fallback) [Default]' -ForegroundColor White
            Write-Host '     [B] Request CDC-NCM directly (modern Windows 11 / 10 UsbNcm)' -ForegroundColor White
            Write-Host '     [C] Inspect Only (check carrier entitlement & USB config, change nothing)' -ForegroundColor White
            Write-Host '     [D] Restore safe MTP / Charging USB function' -ForegroundColor White
            Write-Host '     [Q] Cancel and return' -ForegroundColor Gray
            $adbChoice = (Read-Host -Prompt '   Choose ADB action (A/B/C/D/Q, Enter=A)').Trim().ToUpper()
            if ([string]::IsNullOrWhiteSpace($adbChoice)) { $adbChoice = 'A' }

            switch ($adbChoice) {
                'Q' {
                    Write-Host '   [CANCELLED] No ADB command was sent.' -ForegroundColor DarkGray
                    $script:grandSkipped++
                    return $false
                }
                'C' {
                    $ent = (& $adb shell dumpsys connectivity 2>&1 | Select-String -Pattern 'isCarrierConfig|provisioningApp|Tether' | Select-Object -First 8 | Out-String).Trim()
                    $usbCfg = (& $adb shell getprop sys.usb.config 2>&1 | Out-String).Trim()
                    Write-Host "   [INFO]    sys.usb.config = $usbCfg" -ForegroundColor White
                    if ($ent) {
                        Write-Host '   [INFO]    Connectivity Tethering State (read-only):' -ForegroundColor Cyan
                        $ent -split "`r?`n" | ForEach-Object { Write-Host "             $($_)" -ForegroundColor DarkGray }
                    }
                    $script:grandSkipped++
                    return $true
                }
                'D' {
                    Write-Host '   [INFO]    Restoring default MTP USB function...' -ForegroundColor Cyan
                    & $adb shell svc usb setFunctions mtp 2>&1 | Out-Null
                    $script:grandFixed++
                    return $true
                }
                'B' {
                    Write-Host '   [INFO]    Requesting CDC-NCM USB function...' -ForegroundColor Cyan
                    & $adb shell svc usb setFunctions ncm 2>&1 | Out-Null
                    Start-Sleep -Seconds 3
                    pnputil /scan-devices | Out-Null
                    Start-Sleep -Seconds 2
                    Repair-TetheringDriversAndAdapters
                    $script:grandFixed++
                    return $true
                }
            }
        }

        if ($curFn -match 'rndis|ncm') {
            Write-Host '   [SKIP]    Phone already reports tethering USB function.' -ForegroundColor DarkGray
            $script:grandSkipped++
            return $true
        }

        Write-Host '   [INFO]    Requesting phone to switch USB function to RNDIS...' -ForegroundColor Cyan
        & $adb shell svc usb setFunctions rndis 2>&1 | Out-Null
        Start-Sleep -Seconds 3
        pnputil /scan-devices | Out-Null
        Start-Sleep -Seconds 2

        $netCheck = Get-TetheringNetAdapters
        if ($netCheck.Count -eq 0) {
            Write-Host '   [INFO]    Trying CDC-NCM USB function fallback...' -ForegroundColor Cyan
            & $adb shell svc usb setFunctions ncm 2>&1 | Out-Null
            Start-Sleep -Seconds 3
            pnputil /scan-devices | Out-Null
            Start-Sleep -Seconds 2
        }

        Repair-TetheringDriversAndAdapters
        $script:grandFixed++
        return $true
    } catch {
        Write-Host "   [ERROR]   ADB mode switch failed: $_" -ForegroundColor Red
        $script:grandErrors++
        return $false
    }
}

# -----------------------------------------------------------------------------
# Live 45-Second USB Mode Watcher (Works Without ADB)
# -----------------------------------------------------------------------------
function Start-LiveUsbTetherMonitor {
    param([int]$Seconds = 45)
    Write-Host ''
    Write-Host $dividerLight -ForegroundColor Gray
    Write-Host " [WATCH] Live USB Tethering Monitor (${Seconds}s) — Toggle 'USB tethering' ON on your phone now!" -ForegroundColor Cyan
    Write-Host '         (Works with ANY phone without ADB. Watching for RNDIS / CDC-NCM / Apple USB arrival...)' -ForegroundColor White
    Write-Host $dividerLight -ForegroundColor Gray

    $end = (Get-Date).AddSeconds($Seconds)
    $seen = @{}
    $detectedTether = $false

    while ((Get-Date) -lt $end) {
        $usbDevs = Get-PhoneUsbDevices
        foreach ($d in $usbDevs) {
            $k = "$($d.InstanceId)|$($d.Status)|$($d.Problem)|$($d.Role)"
            if (-not $seen.ContainsKey($k)) {
                $seen[$k] = $true
                $ts = Get-Date -Format 'HH:mm:ss'
                $clr = if ($d.Role -match 'Tethering') { 'Green' } elseif ($d.Status -ne 'OK') { 'Red' } else { 'White' }
                Write-Host " [$ts] $($d.Status) | $($d.Role) | $($d.FriendlyName) | $($d.InstanceId)" -ForegroundColor $clr
                if ($d.Role -match 'Tethering') {
                    $detectedTether = $true
                }
            }
        }

        $netDevs = Get-TetheringNetAdapters
        if ($netDevs.Count -gt 0 -or $detectedTether) {
            Write-Host ''
            Write-Host ' [DETECTED] Phone switched to USB Tethering mode! Applying Windows rules...' -ForegroundColor Green
            Repair-TetheringDriversAndAdapters
            break
        }
        Start-Sleep -Seconds 1
    }

    if (-not $detectedTether -and (Get-TetheringNetAdapters).Count -eq 0) {
        Write-Host ''
        Write-Host ' [WARNING] Phone remained on MTP / Mass Storage the entire watch window and never switched USB mode.' -ForegroundColor Yellow
        Write-Host '           Windows is healthy and ready; the phone OS did not advertise an RNDIS/NCM USB interface.' -ForegroundColor White
        Write-Host '           Checklist for phones whose Settings toggle ignores USB mode switching:' -ForegroundColor White
        Write-Host '             1. Ensure Mobile Data is ON (carrier entitlement checks can block tethering silently).' -ForegroundColor White
        Write-Host '             2. Unplug USB -> Unlock phone -> Plug USB -> Select "USB tethering" in USB Preferences.' -ForegroundColor White
        Write-Host '             3. Try another data cable if the USB prompt does not appear.' -ForegroundColor White
        Write-Host '             4. Last resort (Vivo/Android 16 entitlement bug): enable USB Debugging & pick Option [2].' -ForegroundColor White
    }
}

# -----------------------------------------------------------------------------
# Full Rule-Based Auto-Fix Pipeline (ADB-Free First, Optional ADB Fallback)
# -----------------------------------------------------------------------------
function Invoke-FullAutoFix {
    Write-Host ''
    Write-Host $dividerLight -ForegroundColor Gray
    Write-Host ' [ACTION] Running Rule-Based Windows USB Tethering Repair (No ADB Required)...' -ForegroundColor Cyan
    Write-Host $dividerLight -ForegroundColor Gray

    Ensure-RequiredServices
    Disable-UsbSelectiveSuspend
    Repair-UsbStackAndRescan
    Repair-TetheringDriversAndAdapters

    if ((Get-TetheringNetAdapters).Count -eq 0) {
        Start-LiveUsbTetherMonitor -Seconds 45
    }

    # Only if no tethering adapter appeared after Windows rules + live watch, check optional ADB fallback
    if ((Get-TetheringNetAdapters).Count -eq 0) {
        Invoke-AdbUsbTetherSwitch | Out-Null
    }
}

# -----------------------------------------------------------------------------
# Main Execution & CLI Routing
# -----------------------------------------------------------------------------
Write-Host $dividerHeavy -ForegroundColor Cyan
Write-Host '                       USB TETHERING UNIVERSAL FIX & RECOVERY ENGINE                           ' -ForegroundColor Cyan
Write-Host '                       Developed by : Biraj                                                    ' -ForegroundColor Gray
Write-Host '                       GitHub       : https://github.com/Biraj2004                             ' -ForegroundColor Gray
Write-Host $dividerHeavy -ForegroundColor Cyan
Write-Host ''
Write-Host ('[INFO] Working Directory : ' + (Get-Location).Path) -ForegroundColor White
Write-Host ''

$cliArg = if ($args -and $args.Count -gt 0) { $args[0].ToString().ToLower().Trim() } else { '' }

switch -Regex ($cliArg) {
    '^(--status|-s)$' {
        Render-Dashboard
        exit 0
    }
    '^(--adb)$' {
        Render-Dashboard
        Invoke-AdbUsbTetherSwitch -Interactive | Out-Null
        Write-Host $dividerLight -ForegroundColor Gray
        Write-Host "[SUMMARY] Fixed: $script:grandFixed | Skipped: $script:grandSkipped | Errors: $script:grandErrors" -ForegroundColor Green
        exit 0
    }
    '^(--help|-h|\/\?)$' {
        Write-Host ' Usage: Win_Fix_And_Enable_USB_Tethering.bat [option]' -ForegroundColor Cyan
        Write-Host '   --status, -s   : Show read-only USB & tethering diagnostic dashboard' -ForegroundColor White
        Write-Host '   --auto, -y     : Run rule-based Windows repair + live watch non-interactively' -ForegroundColor White
        Write-Host '   --adb          : Run interactive ADB inspection & non-destructive USB switch' -ForegroundColor White
        Write-Host '   --help, -h     : Show this help message' -ForegroundColor White
        exit 0
    }
    '^(--auto|-y|--yes)$' {
        Render-Dashboard
        Invoke-FullAutoFix
        Write-Host $dividerLight -ForegroundColor Gray
        Write-Host "[SUMMARY] Fixed: $script:grandFixed | Skipped: $script:grandSkipped | Errors: $script:grandErrors" -ForegroundColor Green
        Write-Host '[SUCCESS] USB tethering diagnostic & recovery pass complete.' -ForegroundColor Green
        exit 0
    }
}

$running = $true
while ($running) {
    Render-Dashboard
    Write-Host ' SELECT AN ACTION:' -ForegroundColor Yellow
    Write-Host '   [1] Full Rule-Based Fix & Live Watch (Default) (Works WITHOUT ADB for any phone)' -ForegroundColor White
    Write-Host '   [2] Optional ADB Fallback                      (Only if phone UI blocks RNDIS switch)' -ForegroundColor White
    Write-Host '   [3] Repair Drivers & Enable/Renew Adapter      (Bind RNDIS/NCM, enable NIC, renew IP)' -ForegroundColor White
    Write-Host '   [4] Toggle USB Selective Suspend               (Disable for stability / Restore Enabled)' -ForegroundColor White
    Write-Host '   [5] Soft-Restart Phone USB Node                (Safe software replug of phone USB)' -ForegroundColor White
    Write-Host '   [6] Refresh Status Dashboard                   (Re-scan USB & network adapters)' -ForegroundColor White
    Write-Host '   [7] Exit' -ForegroundColor Gray
    Write-Host ''

    $choice = (Read-Host -Prompt 'Enter your choice (1-7)').Trim()
    switch ($choice) {
        '1' { Invoke-FullAutoFix }
        '2' { Invoke-AdbUsbTetherSwitch -Interactive | Out-Null }
        '3' { Repair-UsbStackAndRescan; Repair-TetheringDriversAndAdapters }
        '4' {
            $cur = Get-UsbSelectiveSuspendState
            if ($cur.AC -eq 'Enabled' -or $cur.DC -eq 'Enabled') { Disable-UsbSelectiveSuspend }
            else { Restore-UsbSelectiveSuspend }
        }
        '5' { Restart-PhoneUsbNode; Repair-TetheringDriversAndAdapters }
        '6' { Write-Host ' [REFRESH] Refreshing diagnostic dashboard...' -ForegroundColor Cyan }
        '7' { $running = $false; break }
        default { Write-Host ' [INVALID] Please enter a number between 1 and 7.' -ForegroundColor Yellow }
    }

    if ($running) {
        Write-Host ''
        Write-Host ' Press Enter to return to menu...' -ForegroundColor Gray
        Read-Host | Out-Null
        Clear-Host
        Write-Host $dividerHeavy -ForegroundColor Cyan
        Write-Host '                       USB TETHERING UNIVERSAL FIX & RECOVERY ENGINE                           ' -ForegroundColor Cyan
        Write-Host '                       Developed by : Biraj                                                    ' -ForegroundColor Gray
        Write-Host '                       GitHub       : https://github.com/Biraj2004                             ' -ForegroundColor Gray
        Write-Host $dividerHeavy -ForegroundColor Cyan
        Write-Host ''
    }
}

Write-Host $dividerLight -ForegroundColor Gray
Write-Host "[SUMMARY] Fixed: $script:grandFixed | Skipped: $script:grandSkipped | Errors: $script:grandErrors" -ForegroundColor Green
Write-Host '[SUCCESS] USB tethering session finished cleanly.' -ForegroundColor Green
