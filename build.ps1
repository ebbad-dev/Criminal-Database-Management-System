$ErrorActionPreference = "Stop"

$env:JAVA_HOME = "C:\tmp\cdms-tools\jdk-17.0.19+10"
$env:Path = "C:\tmp\cdms-tools\apache-maven-3.9.16\bin;$env:JAVA_HOME\bin;$env:Path"

& "C:\tmp\cdms-tools\apache-maven-3.9.16\bin\mvn.cmd" "-Djavax.net.ssl.trustStoreType=Windows-ROOT" "-DskipTests" package
