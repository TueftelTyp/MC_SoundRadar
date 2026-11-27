@echo off
setlocal
cd /d "%~dp0"
if exist "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.8-hotspot\bin\java.exe" set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-25.0.5.8-hotspot"
if not exist "%JAVA_HOME%\bin\java.exe" (
 echo Java 25 not found. Set JAVA_HOME to your JDK 25 directory.
 exit /b 1
)
set "PATH=%JAVA_HOME%\bin;%PATH%"
java -version
if exist gradlew.bat (call gradlew.bat "-Dorg.gradle.java.home=%JAVA_HOME%" clean build & exit /b)
where gradle >nul 2>&1
if not errorlevel 1 (call gradle "-Dorg.gradle.java.home=%JAVA_HOME%" clean build & exit /b)
set "DIST=%LOCALAPPDATA%\SoundRadar\gradle-9.8.2"
if not exist "%DIST%\bin\gradle.bat" (
 powershell -NoProfile -Command "$ErrorActionPreference='Stop'; $d=Join-Path $env:LOCALAPPDATA 'SoundRadar'; New-Item -ItemType Directory -Force $d | Out-Null; $z=Join-Path $d 'gradle.zip'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-9.8.2-bin.zip' -OutFile $z; Expand-Archive $z $d -Force; Remove-Item $z"
 if errorlevel 1 exit /b 1
)
call "%DIST%\bin\gradle.bat" "-Dorg.gradle.java.home=%JAVA_HOME%" clean build
exit /b %errorlevel%
