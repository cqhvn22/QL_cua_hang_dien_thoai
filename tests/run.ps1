$ErrorActionPreference='Stop'
[Console]::OutputEncoding=[System.Text.Encoding]::UTF8
$thuMucGoc=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$thuMucKiemThu=Join-Path $thuMucGoc ('KiemThu-' + (Get-Date -Format 'yyyyMMdd-HHmmss-fff'))
New-Item -ItemType Directory -Path $thuMucKiemThu | Out-Null
New-Item -ItemType File -Path "$thuMucKiemThu/.isolated-tech-check" | Out-Null
Write-Output $thuMucKiemThu
Push-Location $thuMucGoc
try {
    $thuMucLop=Join-Path $thuMucKiemThu 'classes'
    javac -version | Set-Content "$thuMucKiemThu/build.txt"
    javac -encoding UTF-8 -d $thuMucLop -sourcepath src src/Main.java tests/Check.java tests/UiCheck.java tests/Pos.java tests/StaffCheck.java
    if ($LASTEXITCODE) { throw 'Compilation failed' }
    'Build OK - src/Main.java + tests' | Add-Content "$thuMucKiemThu/build.txt"
    foreach ($nhomThu in 'flow','broken','io','ui','pos','staff') {
        $thuMucChay=Join-Path $thuMucKiemThu $nhomThu
        New-Item -ItemType Directory -Path $thuMucChay | Out-Null
        Push-Location $thuMucChay
        try {
            if ($nhomThu -eq 'staff') {
                java '-Dfile.encoding=UTF-8' -cp $thuMucLop StaffCheck 2>&1 | Tee-Object -FilePath "$thuMucKiemThu/staff.log"
            } elseif ($nhomThu -eq 'pos') {
                java '-Dfile.encoding=UTF-8' -cp $thuMucLop Pos 2>&1 | Tee-Object -FilePath "$thuMucKiemThu/pos.log"
            } else {
                java '-Dfile.encoding=UTF-8' -cp $thuMucLop Check $nhomThu 2>&1 | Tee-Object -FilePath "$thuMucKiemThu/$nhomThu.log"
            }
            if ($LASTEXITCODE) { throw "Test failed: $nhomThu" }
            if ($nhomThu -eq 'flow') {
                java '-Dfile.encoding=UTF-8' -cp $thuMucLop Check flow restart 2>&1 | Tee-Object -FilePath "$thuMucKiemThu/flow.log" -Append
                if ($LASTEXITCODE) { throw 'Restart failed' }
            }
        } finally { Pop-Location }
    }
} finally { Pop-Location }
