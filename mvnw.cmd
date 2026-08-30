@echo off
@REM ---------------------------------------------------------------------------
@REM Wrapper minimo de Maven para Portalink.
@REM La primera vez descarga Apache Maven desde Maven Central (~9 MB) y lo deja
@REM dentro de la carpeta .maven\ del proyecto. Despues solo lo reutiliza.
@REM Requiere: Java (ya instalado) + curl y tar (incluidos en Windows 10/11).
@REM ---------------------------------------------------------------------------
setlocal

set "WRAPPER_DIR=%~dp0.maven"
set "MVN_VERSION=3.9.9"
set "MVN_HOME=%WRAPPER_DIR%\apache-maven-%MVN_VERSION%"
set "MVN_CMD=%MVN_HOME%\bin\mvn.cmd"
set "MVN_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MVN_VERSION%/apache-maven-%MVN_VERSION%-bin.zip"
set "MVN_ZIP=%WRAPPER_DIR%\apache-maven-%MVN_VERSION%-bin.zip"

if not exist "%MVN_CMD%" (
  echo [portalink] Maven no encontrado. Descargando Apache Maven %MVN_VERSION% ...
  if not exist "%WRAPPER_DIR%" mkdir "%WRAPPER_DIR%"
  curl -fsSL -o "%MVN_ZIP%" "%MVN_URL%"
  if errorlevel 1 (
    echo [portalink] ERROR: no se pudo descargar Maven. Revisa la conexion a internet.
    exit /b 1
  )
  tar -xf "%MVN_ZIP%" -C "%WRAPPER_DIR%"
  if errorlevel 1 (
    echo [portalink] ERROR: no se pudo descomprimir Maven.
    exit /b 1
  )
  del "%MVN_ZIP%"
  echo [portalink] Maven instalado en %MVN_HOME%
)

if not defined JAVA_HOME set "JAVA_HOME=C:\Program Files\Amazon Corretto\jdk17.0.18_9"

call "%MVN_CMD%" %*
exit /b %ERRORLEVEL%
