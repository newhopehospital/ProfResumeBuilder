@echo off
REM Maven wrapper launcher for Windows
SETLOCAL

if defined JAVA_HOME (
  set "JAVACMD=%JAVA_HOME%\bin\java"
) else (
  set "JAVACMD=java"
)

set "SCRIPT_DIR=%~dp0"
set "WRAPPER_JAR=%SCRIPT_DIR%.mvn\wrapper\maven-wrapper.jar"
set "WRAPPER_MAIN=org.apache.maven.wrapper.MavenWrapperMain"
set "MAVEN_DIST=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.6-bin\3311e1d4\apache-maven-3.9.6"
set "MVN_CMD=%MAVEN_DIST%\bin\mvn.cmd"

if exist "%MVN_CMD%" (
  "%MVN_CMD%" %*
  exit /b %ERRORLEVEL%
)

if exist "%WRAPPER_JAR%" (
  "%JAVACMD%" -cp "%WRAPPER_JAR%" %WRAPPER_MAIN% %*
  exit /b %ERRORLEVEL%
)

echo Maven wrapper could not be initialized.
exit /b 1
ENDLOCAL
