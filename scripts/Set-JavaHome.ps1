param(
    [string]$JavaHome = 'C:\Users\Alex\.jdks\graalvm-jdk-21.0.7'
)

$javaExecutable = Join-Path $JavaHome 'bin\java.exe'
if (-not (Test-Path -LiteralPath $javaExecutable)) {
    throw "JDK was not found at '$JavaHome'. Specify its installation folder with -JavaHome."
}

$javaBin = Join-Path $JavaHome 'bin'
$machinePath = [Environment]::GetEnvironmentVariable('Path', 'Machine')
$pathEntries = $machinePath -split ';' | Where-Object { $_ }

if ($pathEntries -notcontains $javaBin) {
    $machinePath = if ([string]::IsNullOrWhiteSpace($machinePath)) {
        $javaBin
    } else {
        "$machinePath;$javaBin"
    }
    [Environment]::SetEnvironmentVariable('Path', $machinePath, 'Machine')
}

[Environment]::SetEnvironmentVariable('JAVA_HOME', $JavaHome, 'Machine')

# Makes the variables available immediately in the PowerShell window that ran this script.
$env:JAVA_HOME = $JavaHome
if (($env:Path -split ';') -notcontains $javaBin) {
    $env:Path = "$env:Path;$javaBin"
}

Write-Host "JAVA_HOME is set to $JavaHome"
Write-Host 'Restart IntelliJ IDEA so it reads the updated system environment variables.'
