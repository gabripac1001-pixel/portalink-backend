@echo off
REM ============================================================
REM  Inicia el servidor MySQL de Portalink (sin necesidad de admin).
REM  Deja esta ventana ABIERTA mientras trabajas con la plataforma.
REM  Para detener MySQL: cierra la ventana o presiona Ctrl+C.
REM ============================================================
set "MYSQL_BASE=C:\tools\mysql\mysql-9.7.2-winx64"
set "MYSQL_DATA=%MYSQL_BASE%\data"

if not exist "%MYSQL_DATA%" (
  echo [portalink] No existe la carpeta de datos. Inicializando por primera vez...
  "%MYSQL_BASE%\bin\mysqld.exe" --initialize-insecure --datadir="%MYSQL_DATA%" --console
)

echo [portalink] Iniciando MySQL en el puerto 3306 ...
"%MYSQL_BASE%\bin\mysqld.exe" --datadir="%MYSQL_DATA%" --port=3306 --console
