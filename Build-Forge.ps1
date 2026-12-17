[CmdletBinding()]
param(
    [string]$Root = (Split-Path -Parent $PSScriptRoot),
    [switch]$Offline,
    [switch]$Clean,
    [switch]$GameTests,
    [switch]$WithoutRS
)
$ErrorActionPreference = 'Stop'
$modules = 'MAD-Core', 'MAD-Farming', 'MAD-Mining'
$Root = (Resolve-Path -LiteralPath $Root).Path
if (-not $env:JAVA_HOME -or !(Test-Path -LiteralPath "$env:JAVA_HOME\bin\javac.exe") -or
    !(Select-String -Path "$env:JAVA_HOME\release" -Pattern '^JAVA_VERSION="17[."]' -Quiet)) {
    throw 'Set JAVA_HOME to a Java 17 JDK.'
}
# Check the entire set before allowing Gradle to clean or build anything.
$settings = @{}
foreach ($module in $modules) {
    $dir = Join-Path $Root $module
    $config = ConvertFrom-StringData (Get-Content -LiteralPath "$dir\gradle.properties" -Raw)
    if ($config.minecraft_version -ne '1.19.2' -or $config.forge_version -ne '43.5.0' -or
        !(Test-Path -LiteralPath "$dir\src\main\resources\META-INF\mods.toml") -or
        !(Test-Path -LiteralPath "$dir\gradlew.bat")) {
        throw "Unexpected platform or incomplete checkout at $dir"
    }
    $settings[$module] = $config
}
$artifacts = foreach ($module in $modules) {
    $config = $settings[$module]
    $options = @('--console=plain')
    if ($Offline) { $options += '--offline' }
    if ($WithoutRS) { $options += '-PwithoutRS' }
    if ($GameTests -and $module -eq 'MAD-Mining') { $options += '-PwithFarming' }
    if ($Clean) { $options += 'clean' }
    $options += 'build'
    if ($GameTests -and $module -ne 'MAD-Core') { $options += 'runGameTestServer' }
    Push-Location -LiteralPath (Join-Path $Root $module)
    try {
        Write-Host "Building $module for Forge 1.19.2"
        & .\gradlew.bat @options | Out-Host
        if ($LASTEXITCODE -ne 0) { throw "$module failed with exit code $LASTEXITCODE." }
        $jar = Get-Item -LiteralPath "build\libs\$($config.mod_id)-$($config.mod_version).jar"
        if ($module -eq 'MAD-Core' -and !(Test-Path -LiteralPath 'build\forge-dev\mad_core-dev.jar')) {
            throw 'Missing Core development dependency.'
        }
        $jar.FullName
    } finally {
        Pop-Location
    }
}
$artifacts
