@echo off
REM Script de compilación corregido para Windows
REM Sistema FIFO-RPC con GUI

echo ========================================================
echo    Compilador del Sistema FIFO-RPC con GUI
echo    Version: 2.0 (Corregido para Timer)
echo ========================================================
echo.

REM Verificar Java
where javac >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Java no encontrado. Instala JDK 8 o superior
    pause
    exit /b 1
)

echo [OK] Java encontrado
echo.

REM Verificar archivos
echo Verificando archivos necesarios...
set ARCHIVOS_OK=1

if not exist "Proceso.java" (
    echo [X] Falta: Proceso.java
    set ARCHIVOS_OK=0
)
if not exist "PlanificadorFIFO.java" (
    echo [X] Falta: PlanificadorFIFO.java
    set ARCHIVOS_OK=0
)
if not exist "ComponentesGraficos.java" (
    echo [X] Falta: ComponentesGraficos.java
    set ARCHIVOS_OK=0
)
if not exist "InterfazServidorGUI.java" (
    echo [X] Falta: InterfazServidorGUI.java
    set ARCHIVOS_OK=0
)
if not exist "InterfazClienteGUI.java" (
    echo [X] Falta: InterfazClienteGUI.java
    set ARCHIVOS_OK=0
)
if not exist "ServidorRPCGUI.java" (
    echo [X] Falta: ServidorRPCGUI.java
    set ARCHIVOS_OK=0
)
if not exist "ClienteRPCGUI.java" (
    echo [X] Falta: ClienteRPCGUI.java
    set ARCHIVOS_OK=0
)

if %ARCHIVOS_OK%==0 (
    echo.
    echo [ERROR] Faltan archivos necesarios
    pause
    exit /b 1
)

echo [OK] Todos los archivos presentes
echo.

REM Verificar librerías
echo Verificando librerias XML-RPC...
if not exist "xmlrpc-client-3.1.3.jar" (
    echo [ERROR] No se encontro xmlrpc-client-3.1.3.jar
    echo Descarga las librerias de: https://archive.apache.org/dist/ws/xmlrpc/3.1.3/
    pause
    exit /b 1
)
if not exist "ws-commons-util-1.0.2.jar" (
    echo [ERROR] No se encontro ws-commons-util-1.0.2.jar
    echo Descarga las librerias de: https://archive.apache.org/dist/ws/xmlrpc/3.1.3/
    pause
    exit /b 1
)

echo [OK] Librerias encontradas
echo.

REM Classpath
set CP=.;xmlrpc-client-3.1.3.jar;xmlrpc-common-3.1.3.jar;xmlrpc-server-3.1.3.jar;ws-commons-util-1.0.2.jar

REM Limpiar archivos .class anteriores
echo Limpiando archivos .class anteriores...
del /Q *.class 2>nul
echo [OK] Archivos .class eliminados
echo.

REM Compilar
echo ========================================================
echo Compilando codigo Java...
echo ========================================================
echo.

echo Paso 1/3: Compilando clases base...
javac -cp "%CP%" -Xlint:none Proceso.java PlanificadorFIFO.java GeneradorReportes.java GraficadorGantt.java
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Error al compilar clases base
    pause
    exit /b 1
)
echo [OK] Clases base compiladas
echo.

echo Paso 2/3: Compilando componentes GUI...
javac -cp "%CP%" -Xlint:none ComponentesGraficos.java
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Error al compilar ComponentesGraficos
    pause
    exit /b 1
)
echo [OK] ComponentesGraficos compilado
echo.

echo Paso 3/3: Compilando interfaces y clientes/servidores...
javac -cp "%CP%" -Xlint:none InterfazServidorGUI.java InterfazClienteGUI.java ServidorRPCGUI.java ClienteRPCGUI.java ServidorRPC.java ClienteRPC.java
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Error al compilar interfaces/clientes
    pause
    exit /b 1
)
echo [OK] Todas las interfaces compiladas
echo.

echo ========================================================
echo     COMPILACION EXITOSA
echo ========================================================
echo.

REM Contar archivos .class
for /f %%i in ('dir /b *.class 2^>nul ^| find /c /v ""') do set NUM_CLASS=%%i
echo Archivos .class generados: %NUM_CLASS%
echo.

REM Mostrar comandos
echo ========================================================
echo    COMANDOS DE EJECUCION
echo ========================================================
echo.
echo Version GUI (Recomendada):
echo   Servidor: java -cp ".;xmlrpc-*.jar;ws-commons-util-*.jar" ServidorRPCGUI
echo   Cliente:  java -cp ".;xmlrpc-*.jar;ws-commons-util-*.jar" ClienteRPCGUI
echo.
echo Version Consola:
echo   Servidor: java -cp ".;xmlrpc-*.jar;ws-commons-util-*.jar" ServidorRPC
echo   Cliente:  java -cp ".;xmlrpc-*.jar;ws-commons-util-*.jar" ClienteRPC
echo.
echo ========================================================
echo.
echo Sistema listo para usar
echo Lee CORRECCION_ERRORES.md para mas informacion
echo.

pause