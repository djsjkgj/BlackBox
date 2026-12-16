param([string]$JavaHome = $env:JAVA_HOME)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$out = Join-Path $root 'build\compat-tests'
New-Item -ItemType Directory -Force -Path $out | Out-Null
$javac = if ($JavaHome) { Join-Path $JavaHome 'bin\javac.exe' } else { 'javac' }
$java = if ($JavaHome) { Join-Path $JavaHome 'bin\java.exe' } else { 'java' }
& $javac --release 8 -encoding UTF-8 -Xlint:all,-options -classpath $out -d $out `
    (Join-Path $root 'Bcore\src\main\java\top\niunaijun\blackbox\utils\compat\ClientTransactionCompat.java') `
    (Join-Path $PSScriptRoot 'ClientTransactionCompatTest.java')
if ($LASTEXITCODE -ne 0) { throw "javac failed: $LASTEXITCODE" }
& $java -cp $out ClientTransactionCompatTest
if ($LASTEXITCODE -ne 0) { throw "Tests failed: $LASTEXITCODE" }
