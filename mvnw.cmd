@echo off
setlocal
pushd "%~dp0"
for /f "tokens=1,* delims==" %%A in (.mvn\wrapper\maven-wrapper.properties) do if "%%A"=="distributionUrl" set "MVN_URL=%%B"
if not defined MAVEN_USER_HOME set "MAVEN_USER_HOME=%USERPROFILE%\.m2"
set "MVN_CACHE=%MAVEN_USER_HOME%\wrapper\dists\apache-maven-3.9.11"
if not exist "%MVN_CACHE%\bin\mvn.cmd" (
    powershell -NoProfile -Command "$ErrorActionPreference='Stop'; $tmp=Join-Path ([IO.Path]::GetTempPath()) ([guid]::NewGuid().ToString()); New-Item -ItemType Directory -Path $tmp | Out-Null; try { Invoke-WebRequest -UseBasicParsing -Uri $env:MVN_URL -OutFile (Join-Path $tmp 'maven.zip'); Expand-Archive (Join-Path $tmp 'maven.zip') -DestinationPath $tmp; New-Item -ItemType Directory -Force -Path (Split-Path $env:MVN_CACHE) | Out-Null; Move-Item (Join-Path $tmp 'apache-maven-3.9.11') $env:MVN_CACHE } finally { Remove-Item -Recurse -Force $tmp }"
    if errorlevel 1 (popd & exit /b 1)
)
call "%MVN_CACHE%\bin\mvn.cmd" %*
set "RESULT=%ERRORLEVEL%"
popd
exit /b %RESULT%
