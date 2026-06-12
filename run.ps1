$ErrorActionPreference = "Stop"

$projectRoot = "C:\Users\HP\OneDrive\문서\CDMS"
Set-Location -LiteralPath $projectRoot

$env:JAVA_HOME = "C:\tmp\cdms-tools\jdk-17.0.19+10"
$env:Path = "C:\tmp\cdms-tools\apache-maven-3.9.16\bin;$env:JAVA_HOME\bin;$env:Path"

Write-Host "Preparing CDMS..."
& "C:\tmp\cdms-tools\apache-maven-3.9.16\bin\mvn.cmd" "-Djavax.net.ssl.trustStoreType=Windows-ROOT" "-DskipTests" compile dependency:build-classpath "-Dmdep.outputFile=target\classpath.txt"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$classpathRaw = (Get-Content -Raw -LiteralPath "target\classpath.txt").Trim()
$entries = $classpathRaw -split ";"
$javaFxPath = ($entries | Where-Object { $_ -match "javafx" }) -join ";"
$libraryPath = ($entries | Where-Object { $_ -notmatch "javafx" }) -join ";"
$appClasspath = "target\classes;$libraryPath"

Write-Host "Launching CDMS..."
& "C:\tmp\cdms-tools\jdk-17.0.19+10\bin\java.exe" --module-path $javaFxPath --add-modules javafx.controls -cp $appClasspath com.crimedb.Main
