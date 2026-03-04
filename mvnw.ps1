#!/usr/bin/env pwsh

# Simple Maven Wrapper for PowerShell
# Automatically downloads Maven and runs it

$JAVA_HOME = $env:JAVA_HOME
if (-not $JAVA_HOME) {
    Write-Error "JAVA_HOME environment variable not set"
    exit 1
}

$MAVEN_WRAPPER_JAR = Join-Path $PSScriptRoot ".mvn\wrapper\maven-wrapper.jar"
$MAVEN_REPO = "https://repo.maven.apache.org/maven2"
$MAVEN_VERSION = "3.9.6"
$WRAPPER_URL = "$MAVEN_REPO/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar"

if (-not (Test-Path $MAVEN_WRAPPER_JAR)) {
    Write-Host "Downloading Maven Wrapper..."
    $wc = New-Object System.Net.WebClient
    $wc.DownloadFile($WRAPPER_URL, $MAVEN_WRAPPER_JAR)
}

$JAVA_EXE = Join-Path $JAVA_HOME "bin\java.exe"
& $JAVA_EXE -cp $MAVEN_WRAPPER_JAR org.apache.maven.wrapper.MavenWrapperMain $args
