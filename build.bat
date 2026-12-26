@echo off
setlocal EnableExtensions
cd /d "%~dp0" || exit /b 1

title UtilsTools 1.2.1 - Build

echo ========================================
echo          UtilsTools 1.2.1 - BUILD
echo ========================================
echo.

rem This path was confirmed on the user's PC by `gradle --version`.
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-25.0.5.8-hotspot"

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo ERRO: java.exe nao encontrado em:
    echo "%JAVA_HOME%\bin\java.exe"
    echo.
    echo Verifique se o JDK 25 esta instalado nesse caminho.
    goto :fail
)
if not exist "%JAVA_HOME%\bin\javac.exe" (
    echo ERRO: javac.exe nao encontrado. Instale um JDK 25 completo, nao apenas JRE.
    goto :fail
)

set "PATH=%JAVA_HOME%\bin;%PATH%"
set "JDK_MAJOR="
for /f "tokens=2" %%V in ('"%JAVA_HOME%\bin\javac.exe" -version 2^>^&1') do set "JDK_VERSION=%%V"
for /f "tokens=1 delims=." %%M in ("%JDK_VERSION%") do set "JDK_MAJOR=%%M"

if not "%JDK_MAJOR%"=="25" (
    echo ERRO: esperado JDK 25, encontrado: %JDK_VERSION%
    goto :fail
)

echo JDK selecionado:
echo "%JAVA_HOME%"
echo.
echo Versao do Java:
"%JAVA_HOME%\bin\java.exe" -version
echo.
echo Versao do compilador:
"%JAVA_HOME%\bin\javac.exe" -version
echo.

where gradle >nul 2>&1
if errorlevel 1 (
    echo ERRO: Gradle nao foi encontrado no PATH.
    echo Instale Gradle 9.2 ou superior e tente novamente.
    goto :fail
)

echo Conferindo a JVM usada pelo Gradle...
call gradle --stop >nul 2>&1
call gradle --version
if errorlevel 1 goto :fail

echo.
echo Iniciando: gradle build
call gradle build
set "BUILD_EXIT=%ERRORLEVEL%"
echo.
if "%BUILD_EXIT%"=="0" (
    echo ========================================
    echo BUILD CONCLUIDO COM SUCESSO!
    echo JAR: build\libs\utilstools-1.2.1.jar
    echo ========================================
) else (
    echo ========================================
    echo BUILD FALHOU. Veja os erros acima.
    echo ========================================
)
echo.
pause
exit /b %BUILD_EXIT%

:fail
echo.
pause
exit /b 1
