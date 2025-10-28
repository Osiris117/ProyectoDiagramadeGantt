#!/bin/bash

# Script de compilación corregido para evitar errores de Timer
# Sistema FIFO-RPC con GUI

echo "╔════════════════════════════════════════════════════════╗"
echo "║   🔧 Compilador del Sistema FIFO-RPC con GUI          ║"
echo "║   Versión: 2.0 (Corregido para Timer)                 ║"
echo "╚════════════════════════════════════════════════════════╝"
echo ""

# Colores
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Función para verificar archivos
verificar_archivos() {
    echo -e "${BLUE}Verificando archivos...${NC}"

    archivos_necesarios=(
        "Proceso.java"
        "PlanificadorFIFO.java"
        "GeneradorReportes.java"
        "GraficadorGantt.java"
        "ComponentesGraficos.java"
        "InterfazServidorGUI.java"
        "InterfazClienteGUI.java"
        "ServidorRPCGUI.java"
        "ClienteRPCGUI.java"
        "ServidorRPC.java"
        "ClienteRPC.java"
    )

    todos_presentes=true
    for archivo in "${archivos_necesarios[@]}"; do
        if [ ! -f "$archivo" ]; then
            echo -e "${RED}✗ Falta: $archivo${NC}"
            todos_presentes=false
        else
            echo -e "${GREEN}✓ $archivo${NC}"
        fi
    done

    if [ "$todos_presentes" = false ]; then
        echo -e "\n${RED}Error: Faltan archivos necesarios${NC}"
        exit 1
    fi

    echo -e "\n${GREEN}✓ Todos los archivos presentes${NC}\n"
}

# Función para verificar librerías
verificar_librerias() {
    echo -e "${BLUE}Verificando librerías XML-RPC...${NC}"

    if ! ls xmlrpc-*.jar 1> /dev/null 2>&1; then
        echo -e "${RED}✗ No se encontraron archivos xmlrpc-*.jar${NC}"
        echo -e "${YELLOW}Descarga las librerías de: https://archive.apache.org/dist/ws/xmlrpc/3.1.3/${NC}"
        exit 1
    fi

    if ! ls ws-commons-util-*.jar 1> /dev/null 2>&1; then
        echo -e "${RED}✗ No se encontró ws-commons-util-*.jar${NC}"
        echo -e "${YELLOW}Descarga las librerías de: https://archive.apache.org/dist/ws/xmlrpc/3.1.3/${NC}"
        exit 1
    fi

    echo -e "${GREEN}✓ Librerías encontradas:${NC}"
    ls -1 xmlrpc-*.jar ws-commons-util-*.jar 2>/dev/null | sed 's/^/  /'
    echo ""
}

# Función para compilar
compilar() {
    echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
    echo -e "${BLUE}Compilando código Java...${NC}"
    echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}\n"

    # LIMPIAR archivos .class anteriores para evitar problemas de cache
    echo -e "${YELLOW}Limpiando archivos .class anteriores...${NC}"
    rm -f *.class 2>/dev/null
    echo -e "${GREEN}✓ Archivos .class eliminados${NC}\n"

    # Classpath
    if [[ "$OSTYPE" == "msys" ]] || [[ "$OSTYPE" == "win32" ]]; then
        CP=".;xmlrpc-client-3.1.3.jar;xmlrpc-common-3.1.3.jar;xmlrpc-server-3.1.3.jar;ws-commons-util-1.0.2.jar"
    else
        CP=".:xmlrpc-client-3.1.3.jar:xmlrpc-common-3.1.3.jar:xmlrpc-server-3.1.3.jar:ws-commons-util-1.0.2.jar"
    fi

    # Compilar en orden (clases base primero)
    echo -e "${YELLOW}Paso 1/3: Compilando clases base...${NC}"
    javac -cp "$CP" -Xlint:none Proceso.java PlanificadorFIFO.java GeneradorReportes.java GraficadorGantt.java

    if [ $? -ne 0 ]; then
        echo -e "\n${RED}✗ Error al compilar clases base${NC}"
        exit 1
    fi
    echo -e "${GREEN}✓ Clases base compiladas${NC}\n"

    echo -e "${YELLOW}Paso 2/3: Compilando componentes GUI...${NC}"
    javac -cp "$CP" -Xlint:none ComponentesGraficos.java

    if [ $? -ne 0 ]; then
        echo -e "\n${RED}✗ Error al compilar ComponentesGraficos${NC}"
        exit 1
    fi
    echo -e "${GREEN}✓ ComponentesGraficos compilado${NC}\n"

    echo -e "${YELLOW}Paso 3/3: Compilando interfaces y clientes/servidores...${NC}"
    javac -cp "$CP" -Xlint:none InterfazServidorGUI.java InterfazClienteGUI.java ServidorRPCGUI.java ClienteRPCGUI.java ServidorRPC.java ClienteRPC.java

    if [ $? -ne 0 ]; then
        echo -e "\n${RED}✗ Error al compilar interfaces/clientes${NC}"
        exit 1
    fi
    echo -e "${GREEN}✓ Todas las interfaces compiladas${NC}\n"

    echo -e "${GREEN}═══════════════════════════════════════════════════════${NC}"
    echo -e "${GREEN}✓✓✓ COMPILACIÓN EXITOSA ✓✓✓${NC}"
    echo -e "${GREEN}═══════════════════════════════════════════════════════${NC}\n"

    # Contar archivos .class
    num_class=$(ls -1 *.class 2>/dev/null | wc -l)
    echo -e "${GREEN}Archivos .class generados: $num_class${NC}\n"

    mostrar_comandos_ejecucion
}

# Función para mostrar comandos de ejecución
mostrar_comandos_ejecucion() {
    echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
    echo -e "${BLUE}   COMANDOS DE EJECUCIÓN${NC}"
    echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}\n"

    echo -e "${YELLOW}Versión GUI (Recomendada):${NC}"
    if [[ "$OSTYPE" == "msys" ]] || [[ "$OSTYPE" == "win32" ]]; then
        echo -e "  ${GREEN}Servidor:${NC} java -cp \".;xmlrpc-*.jar;ws-commons-util-*.jar\" ServidorRPCGUI"
        echo -e "  ${GREEN}Cliente:${NC}  java -cp \".;xmlrpc-*.jar;ws-commons-util-*.jar\" ClienteRPCGUI"
    else
        echo -e "  ${GREEN}Servidor:${NC} java -cp \".:xmlrpc-*.jar:ws-commons-util-*.jar\" ServidorRPCGUI"
        echo -e "  ${GREEN}Cliente:${NC}  java -cp \".:xmlrpc-*.jar:ws-commons-util-*.jar\" ClienteRPCGUI"
    fi

    echo ""
    echo -e "${YELLOW}Versión Consola:${NC}"
    if [[ "$OSTYPE" == "msys" ]] || [[ "$OSTYPE" == "win32" ]]; then
        echo -e "  ${GREEN}Servidor:${NC} java -cp \".;xmlrpc-*.jar;ws-commons-util-*.jar\" ServidorRPC"
        echo -e "  ${GREEN}Cliente:${NC}  java -cp \".;xmlrpc-*.jar;ws-commons-util-*.jar\" ClienteRPC"
    else
        echo -e "  ${GREEN}Servidor:${NC} java -cp \".:xmlrpc-*.jar:ws-commons-util-*.jar\" ServidorRPC"
        echo -e "  ${GREEN}Cliente:${NC}  java -cp \".:xmlrpc-*.jar:ws-commons-util-*.jar\" ClienteRPC"
    fi

    echo ""
    echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}\n"
}

# Función principal
main() {
    verificar_archivos
    verificar_librerias
    compilar

    echo -e "${GREEN}╔════════════════════════════════════════════════════════╗${NC}"
    echo -e "${GREEN}║   ✓ Sistema listo para usar                           ║${NC}"
    echo -e "${GREEN}║   Lee CORRECCION_ERRORES.md para más información      ║${NC}"
    echo -e "${GREEN}╚════════════════════════════════════════════════════════╝${NC}"
}

# Ejecutar
main