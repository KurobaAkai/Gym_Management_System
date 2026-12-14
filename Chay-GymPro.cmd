@echo off
setlocal
cd /d "%~dp0"
set "JAVA=java"
if exist "%JAVA_HOME%\bin\java.exe" set "JAVA=%JAVA_HOME%\bin\java.exe"
if exist "runtime\bin\java.exe" set "JAVA=runtime\bin\java.exe"
set "APP=GymProStudent.jar"
if exist "%APP%" goto run
set "APP=target\GymProStudent.jar"
if exist "%APP%" goto run
echo Building GymPro Student with Maven Wrapper and JDK 21...
call mvnw.cmd -B -ntp package
if errorlevel 1 goto fail
:run
"%JAVA%" -jar "%APP%" %*
if errorlevel 1 goto fail
exit /b 0
:fail
echo Cannot start GymPro. Check README.md or use the portable Windows edition.
pause
exit /b 1
