# Build native CleanTV.exe using .NET Framework C# compiler
$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
$windowsDir = Split-Path -Parent $scriptDir
$srcFile = Join-Path $windowsDir "src\Program.cs"
$outFile = Join-Path $windowsDir "CleanTV.exe"

$cscCandidates = @(
    "C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe",
    "C:\Windows\Microsoft.NET\Framework\v4.0.30319\csc.exe"
)

$csc = $null
foreach ($cand in $cscCandidates) {
    if (Test-Path $cand) {
        $csc = $cand
        break
    }
}

if (-not $csc) {
    Write-Error "Microsoft Visual C# Compiler (csc.exe) not found."
    exit 1
}

$fwDir = Split-Path -Parent $csc
$winMetaDir = "C:\Windows\System32\WinMetadata"
$refs = @(
    "System.Drawing.dll",
    "System.Windows.Forms.dll",
    (Join-Path $fwDir "System.Runtime.dll"),
    (Join-Path $fwDir "System.Threading.Tasks.dll"),
    (Join-Path $fwDir "System.Runtime.WindowsRuntime.dll"),
    (Join-Path $fwDir "System.Runtime.InteropServices.WindowsRuntime.dll"),
    (Join-Path $winMetaDir "Windows.Services.winmd"),
    (Join-Path $winMetaDir "Windows.Foundation.winmd")
)
foreach ($r in $refs) {
    if ($r -match '^[A-Za-z]:\\' -and -not (Test-Path $r)) {
        Write-Error "Required Windows Store reference missing: $r"
        exit 1
    }
}
$refArg = "/r:" + ($refs -join ",")

Write-Host "Compiling CleanTV.exe with $csc (with native Windows.Services.Store IAP support)..."
& $csc /target:winexe /platform:x64 /optimize+ $refArg /out:"$outFile" "$srcFile"

if ($LASTEXITCODE -ne 0) {
    Write-Error "Compilation failed with exit code $LASTEXITCODE"
    exit $LASTEXITCODE
}

Write-Host "Build successful: $outFile ($((Get-Item $outFile).Length) bytes)"
