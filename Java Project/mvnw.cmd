@REM Maven wrapper launcher script for Windows
@echo off
setlocal

REM Auto-detect JAVA_HOME if not already configured in environment
if not defined JAVA_HOME (
    for /d %%D in ("%ProgramFiles%\Java\jdk*" "%ProgramFiles%\Eclipse Adoptium\jdk*" "%ProgramFiles%\Amazon Corretto\jdk*") do (
        if exist "%%D\bin\javac.exe" set "JAVA_HOME=%%D"
    )
)

set MAVEN_CMD=%~dp0apache-maven-3.9.9\bin\mvn.cmd
if exist "%MAVEN_CMD%" (
    call "%MAVEN_CMD%" %*
) else (
    call mvn %*
)

