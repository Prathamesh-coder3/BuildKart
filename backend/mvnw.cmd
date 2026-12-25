@echo off
setlocal
set MAVEN_VERSION=3.9.9
set BASE_DIR=%~dp0
where mvn >nul 2>nul
if %ERRORLEVEL% EQU 0 (
  mvn -f "%BASE_DIR%pom.xml" %*
  exit /b %ERRORLEVEL%
)
set CACHE_DIR=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%
set MAVEN_BIN=%CACHE_DIR%\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd
if not exist "%MAVEN_BIN%" (
  if not exist "%CACHE_DIR%" mkdir "%CACHE_DIR%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest 'https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip' -OutFile '%CACHE_DIR%\maven.zip'; Expand-Archive -Force '%CACHE_DIR%\maven.zip' '%CACHE_DIR%'"
  if errorlevel 1 exit /b 1
)
call "%MAVEN_BIN%" -f "%BASE_DIR%pom.xml" %*
exit /b %ERRORLEVEL%
