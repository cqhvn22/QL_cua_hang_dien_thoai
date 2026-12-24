$ErrorActionPreference='Stop'
[Console]::OutputEncoding=[System.Text.Encoding]::UTF8
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$testDir=Join-Path $root ('KiemThu-' + (Get-Date -Format 'yyyyMMdd-HHmmss-fff'))
New-Item -ItemType Directory -Path $testDir | Out-Null
New-Item -ItemType File -Path "$testDir/.isolated-tech-check" | Out-Null
Write-Output $testDir
Push-Location $root
try {
    $classes=Join-Path $testDir 'classes'
    javac -version | Set-Content "$testDir/build.txt"
    javac -encoding UTF-8 -d $classes -sourcepath src src/Main.java tests/Check.java tests/UiCheck.java tests/Pos.java tests/StaffCheck.java
    if ($LASTEXITCODE) { throw 'Compilation failed' }
    'Build OK - src/Main.java + tests' | Add-Content "$testDir/build.txt"
    foreach ($mode in 'flow','broken','io','ui','pos','staff') {
        $folder=Join-Path $testDir $mode
        New-Item -ItemType Directory -Path $folder | Out-Null
        Push-Location $folder
        try {
            if ($mode -eq 'staff') {
                java '-Dfile.encoding=UTF-8' -cp $classes StaffCheck 2>&1 | Tee-Object -FilePath "$testDir/staff.log"
            } elseif ($mode -eq 'pos') {
                java '-Dfile.encoding=UTF-8' -cp $classes Pos 2>&1 | Tee-Object -FilePath "$testDir/pos.log"
            } else {
                java '-Dfile.encoding=UTF-8' -cp $classes Check $mode 2>&1 | Tee-Object -FilePath "$testDir/$mode.log"
            }
            if ($LASTEXITCODE) { throw "Test failed: $mode" }
            if ($mode -eq 'flow') {
                java '-Dfile.encoding=UTF-8' -cp $classes Check flow restart 2>&1 | Tee-Object -FilePath "$testDir/flow.log" -Append
                if ($LASTEXITCODE) { throw 'Restart failed' }
            }
        } finally { Pop-Location }
    }
} finally { Pop-Location }
