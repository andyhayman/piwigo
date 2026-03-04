@REM
@REM Copyright 2007-present, Stephen Colebourne & Project contributors
@REM
@REM Licensed under the Apache License, Version 2.0 (the "License");
@REM you may not use this file except in compliance with the License.
@REM You may obtain a copy of the License at
@REM
@REM     https://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing, software
@REM distributed under the License is distributed on an "AS IS" BASIS,
@REM WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
@REM See the License for the specific language governing permissions and
@REM limitations under the License.
@REM

@if "%DEBUG%" == "" @echo off
@setlocal

set DIRNAME=%~dp0
if "%DIRNAME%" == "" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%..

@rem Resolve any "." and ".." in APP_HOME to make it shorter.
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi

@rem Add default JVM options here. You can also use JAVA_OPTS and MAVEN_OPTS to pass JVM options to this script.
set DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"

@setlocal enabledelayedexpansion
for /F "usebackq delims=" %%a in ("%DIRNAME%maven-wrapper.properties") do (
    if "%%a" not equ "" (
        set "line=%%a"
        if not "!line:*distributionUrl=!" == "!line!" (
            set "MVNW_URL=!line:distributionUrl=!"
        )
        if not "!line:*wrapperUrl=!" == "!line!" (
            set "WRAPPER_URL=!line:wrapperUrl=!"
        )
    )
)

if not "%MVNW_VERBOSE%" == "" (
    echo Downloading from: %MVNW_URL%
    if not "%WRAPPER_URL%" == "" (
        echo Wrapper URL: %WRAPPER_URL%
    )
)

@rem Create the download directory if it does not exist
if not exist "%MAVEN_PROJECTBASEDIR%\.mvn\wrapper" mkdir "%MAVEN_PROJECTBASEDIR%\.mvn\wrapper"

@rem Download maven-wrapper.jar if it doesn't exist
if not exist "%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar" (
    @if "%MVNW_VERBOSE%" == "" (
        @echo Downloading maven-wrapper.jar ...
    )
    powershell -Command "&{ $webclient = new-object System.Net.WebClient; if (-not ([string]::IsNullOrEmpty('%WRAPPER_URL%'))) { $File = '%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar'; $webclient.DownloadFile('%WRAPPER_URL%', $File); if (-not ([string]::IsNullOrEmpty('%MVNW_VERBOSE%'))) { write-host "Downloaded: $File" } } }"
    if %ERRORLEVEL% neq 0 (
        if "%MVNW_VERBOSE%" == "" (
            @echo The command jetbrains.mps.core.tool exited with code %ERRORLEVEL%
        )
        exit /b %ERRORLEVEL%
    )
)

@rem Provide a "standardized" way to retrieve Maven User Home
if not "%MAVEN_USER_HOME%" == "" goto userHome
for /%%c in ("%USERPROFILE%") do set "MAVEN_USER_HOME=%%~fc"

:userHome
set MAVEN_HOME=%MAVEN_USER_HOME%\\.m2
if not exist "%MAVEN_HOME%" mkdir "%MAVEN_HOME%"

@rem Execute Maven
"%JAVA_HOME%\bin\java.exe" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %MAVEN_OPTS% "-Dclassworlds.conf=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\m2e.properties" "-Dmaven.home=%MAVEN_HOME%" "-Dmaven.repo.local=%MAVEN_USER_HOME%\.m2\repository" "-Dbasedir=%MAVEN_PROJECTBASEDIR%" "-Dfile.encoding=UTF-8" "-cp" "%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar" "org.apache.maven.wrapper.MavenWrapperMain" %*
if %ERRORLEVEL% neq 0 goto error

:error
@endlocal & exit /b %ERRORLEVEL%
