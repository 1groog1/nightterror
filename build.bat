@echo off
setlocal
cd /d "%~dp0"
echo ================================================
echo NIGHT TERROR - Minecraft 1.20.1 Forge
echo ================================================
where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: Java was not found. Install Java JDK 17.
  pause
  exit /b 1
)
set "DIST=%~dp0.gradle-dist"
set "GRADLE_HOME=%DIST%\gradle-8.1.1"
set "GRADLE_BIN=%GRADLE_HOME%\bin\gradle.bat"
set "GRADLE_ZIP=%DIST%\gradle-8.1.1-bin.zip"
if not exist "%GRADLE_BIN%" (
  echo Downloading Gradle 8.1.1. Please wait...
  if not exist "%DIST%" mkdir "%DIST%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-8.1.1-bin.zip' -OutFile '%GRADLE_ZIP%'; Expand-Archive -LiteralPath '%GRADLE_ZIP%' -DestinationPath '%DIST%' -Force"
  if errorlevel 1 (
    echo ERROR: Gradle download or extraction failed.
    echo Check your internet connection and try again.
    pause
    exit /b 1
  )
)
if not exist "%GRADLE_BIN%" (
  echo ERROR: Gradle executable was not found after extraction.
  pause
  exit /b 1
)
echo Starting mod build. First build may take several minutes.
call "%GRADLE_BIN%" --no-daemon build
if errorlevel 1 (
  echo BUILD FAILED. Send a screenshot of the error above.
  pause
  exit /b 1
)
echo BUILD SUCCESSFUL.
echo Check the build\libs folder for the mod JAR.
explorer "%~dp0build\libs"
pause
endlocal
