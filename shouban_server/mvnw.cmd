@echo off
setlocal

set "MAVEN_PROJECTBASEDIR=%~dp0"
set "WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"
set "WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties"
set "WRAPPER_URL=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar"

if "%JAVA_HOME%"=="" (
    echo Error: JAVA_HOME is not set. >&2
    echo Please set JAVA_HOME to the path of your JDK installation. >&2
    exit /b 1
)

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo Error: JAVA_HOME is set to an invalid directory: %JAVA_HOME% >&2
    exit /b 1
)

if not exist "%WRAPPER_JAR%" (
    echo Downloading maven-wrapper.jar...
    powershell -Command "& { Invoke-WebRequest -Uri '%WRAPPER_URL%' -OutFile '%WRAPPER_JAR%' }"
    if errorlevel 1 (
        echo Error: failed to download maven-wrapper.jar >&2
        exit /b 1
    )
)

"%JAVA_HOME%\bin\java.exe" -cp "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
