# 📦 Sistema de Planificación FIFO Distribuido con RPC

## 🎯 Resumen del Proyecto

Has recibido un sistema completo de planificación de procesos distribuidos que implementa el algoritmo **FIFO (First In First Out)** utilizando **XML-RPC** como mecanismo de comunicación entre procesos.

---

## 📁 Archivos Generados (11 archivos)

### 🔵 Archivos Java (7 archivos)

#### 1. **Proceso.java** (6.7 KB)
Clase que representa un proceso individual en el sistema.
- **Contiene:** Todos los atributos del proceso (tiempos, estados, métricas)
- **Funcionalidad:** Cálculo automático de métricas (E, F, P)
- **Fórmulas implementadas:**
    - `E = F - t` (Tiempo de Espera)
    - `F = t + E` (Tiempo de Finalización)
    - `P = F / t` (Penalización)

#### 2. **PlanificadorFIFO.java** (17 KB)
Núcleo del sistema de planificación.
- **Funcionalidad:**
    - Gestión de cola FIFO
    - Ejecución secuencial NO APROPIATIVA
    - Control de clientes conectados
    - Estadísticas en tiempo real
    - Persistencia por IP
- **Características:**
    - Thread-safe (sincronización completa)
    - Monitor de clientes inactivos
    - Timeout automático

#### 3. **GeneradorReportes.java** (17 KB)
Sistema completo de generación de reportes y tablas.
- **Genera 7 tablas:**
    1. Tabla de Resumen de Procesos
    2. Tabla de Procesos (CPU y asignación)
    3. Tabla de Tiempos de Espera
    4. Tabla de Tiempos de Finalización
    5. Tabla de Penalización
    6. Estadísticas por Cliente
    7. Estadísticas Globales
- **Incluye:** Promedios, análisis y métricas detalladas

#### 4. **GraficadorGantt.java** (9.6 KB)
Generador de gráficas y visualizaciones.
- **Genera:**
    - Diagrama de Gantt en consola ASCII
    - Gráficos de barras de tiempos
    - Comparativos por cliente
    - Comparativos por proceso
- **Visualiza:** Espera vs. Ejecución de forma gráfica

#### 5. **ServidorRPC.java** (13 KB)
Servidor RPC que gestiona el planificador.
- **Funcionalidad:**
    - Inicia servidor XML-RPC en puerto 8080
    - Detecta y muestra IPs disponibles
    - Monitorea clientes en tiempo real
    - Coordina inicio de planificación
    - Genera reportes finales completos
- **Incluye:** Manejo de señales y limpieza de recursos

#### 6. **ClienteRPC.java** (18 KB)
Cliente RPC para enviar procesos al planificador.
- **Funcionalidad:**
    - Conexión al servidor RPC
    - Envío de múltiples procesos
    - Modo automático (tiempos aleatorios)
    - Modo manual (tiempos personalizados)
    - Recuperación de estadísticas previas
    - Resúmenes por sesión
- **Características:**
    - Reintentos automáticos
    - Manejo de timeouts
    - Estadísticas acumuladas

---

### 📘 Documentación (3 archivos)

#### 7. **README.md** (9.8 KB)
Documentación principal del proyecto.
- **Contenido:**
    - Descripción completa del proyecto
    - Tabla de parámetros y fórmulas
    - Instrucciones de compilación
    - Instrucciones de ejecución
    - Conexión entre computadoras
    - Solución de problemas
    - Casos de uso
    - Algoritmo FIFO explicado

#### 8. **EXCEPCIONES.md** (13 KB)
Documentación detallada del manejo de excepciones.
- **Contenido:**
    - 8 categorías de excepciones
    - Causa de cada excepción
    - Ubicación en el código
    - Estrategia de recuperación
    - Mensajes al usuario
    - Mejores prácticas
    - Casos de prueba

**Excepciones documentadas:**
1. Excepciones de Conectividad (ConnectException, SocketTimeoutException, UnknownHostException)
2. Excepciones de RPC (XmlRpcException)
3. Excepciones de Validación (NumberFormatException, IllegalArgumentException)
4. Excepciones de Estado (Planificación no iniciada/completada)
5. Excepciones de Concurrencia (InterruptedException)
6. Excepciones de I/O
7. Excepciones de Recursos
8. Códigos de error personalizados

#### 9. **GUIA_RAPIDA.md** (19 KB)
Guía de inicio rápido con ejemplos reales.
- **Contenido:**
    - Inicio en 5 minutos
    - Ejemplos de output real
    - Escenarios paso a paso
    - Outputs esperados del servidor
    - Outputs esperados del cliente
    - Ejemplos de reportes generados
    - Solución de problemas comunes
    - Comandos útiles
    - Checklist de ejecución

---

### 🔧 Scripts de Ejecución (2 archivos)

#### 10. **ejecutar.sh** (3.4 KB)
Script de ayuda para Linux/Mac.
- **Comandos:**
    - `./ejecutar.sh compilar` - Compila el proyecto
    - `./ejecutar.sh servidor` - Inicia el servidor
    - `./ejecutar.sh cliente` - Inicia un cliente
    - `./ejecutar.sh limpiar` - Limpia archivos .class
    - `./ejecutar.sh ayuda` - Muestra ayuda
- **Características:**
    - Verifica dependencias
    - Colores en terminal
    - Mensajes informativos
    - Manejo de errores

#### 11. **ejecutar.bat** (2.2 KB)
Script de ayuda para Windows.
- **Comandos:**
    - `ejecutar.bat compilar` - Compila el proyecto
    - `ejecutar.bat servidor` - Inicia el servidor
    - `ejecutar.bat cliente` - Inicia un cliente
    - `ejecutar.bat limpiar` - Limpia archivos .class
    - `ejecutar.bat ayuda` - Muestra ayuda

---

## 🚀 Inicio Rápido

### 1️⃣ Descargar XML-RPC

Necesitas descargar Apache XML-RPC 3.1.3:
```bash
wget https://archive.apache.org/dist/ws/xmlrpc/apache-xmlrpc-3.1.3-bin.tar.gz
tar -xzf apache-xmlrpc-3.1.3-bin.tar.gz
```

Coloca estos 4 JARs en el mismo directorio del proyecto:
- `xmlrpc-client-3.1.3.jar`
- `xmlrpc-common-3.1.3.jar`
- `xmlrpc-server-3.1.3.jar`
- `ws-commons-util-1.0.2.jar`

### 2️⃣ Compilar

**Linux/Mac:**
```bash
chmod +x ejecutar.sh
./ejecutar.sh compilar
```

**Windows:**
```cmd
ejecutar.bat compilar
```

### 3️⃣ Ejecutar

**Terminal 1 (Servidor):**
```bash
./ejecutar.sh servidor
```

**Terminal 2 (Cliente 1):**
```bash
./ejecutar.sh cliente
# Configurar: localhost, C1, 5 procesos, modo automático
```

**Terminal 3 (Cliente 2):**
```bash
./ejecutar.sh cliente
# Configurar: localhost, C2, 3 procesos, modo automático
```

**En el Servidor:**
- Presiona ENTER para iniciar planificación
- Espera a que procesen todos los procesos
- Presiona ENTER para ver reportes completos

---

## 📊 Características Principales

### ✅ Implementadas

1. **Planificación FIFO**
    - Orden de llegada respetado
    - Política NO APROPIATIVA
    - Ejecución secuencial completa

2. **Comunicación RPC**
    - XML-RPC entre procesos
    - Soporte multi-cliente
    - Conexión entre computadoras

3. **Tablas y Reportes**
    - ✅ Tabla de Resumen de Procesos
    - ✅ Tabla de Procesos
    - ✅ Tabla de Tiempos de Espera
    - ✅ Tabla de Tiempos de Finalización
    - ✅ Tabla de Penalización
    - ✅ Estadísticas por Cliente
    - ✅ Estadísticas Globales

4. **Gráficas**
    - ✅ Diagrama de Gantt en consola
    - ✅ Gráficos comparativos
    - ✅ Visualización de métricas

5. **Gestión de Clientes**
    - Persistencia de estadísticas por IP
    - Reconexión automática
    - Estadísticas acumuladas
    - Timeout de inactividad

6. **Manejo de Excepciones**
    - 8 categorías de excepciones
    - Reintentos automáticos
    - Mensajes informativos
    - Recuperación ordenada

7. **Interactividad**
    - Pregunta cantidad de procesos al inicio
    - Modo automático y manual
    - Resumen en cliente
    - Resumen completo en servidor
    - Cola visible en tiempo real

8. **Red Multi-computadora**
    - Detección automática de IPs
    - Configuración de firewall documentada
    - Soporte para LAN
    - Instrucciones claras

---

## 🎓 Conceptos Implementados

### Algoritmo FIFO
- **Política:** No Apropiativa
- **Orden:** Primero en llegar, primero en salir
- **Implementación:** Cola LinkedList con sincronización

### Parámetros Calculados
- **t** (Tiempo CPU): Configurado por el usuario
- **C** (Tiempo Creación): Fijo en 100ms
- **E** (Tiempo Espera): Calculado como E = F - t
- **F** (Tiempo Finalización): Calculado como F = t + E
- **P** (Penalización): Calculado como P = F / t

### Comunicación RPC
- Protocolo: XML-RPC sobre HTTP
- Puerto: 8080
- Timeout: Conexión 5s, Respuesta 15s
- Serialización: Automática por XML-RPC

---

## 🔍 Estructura de Clases

```
┌─────────────────┐
│   ClienteRPC    │
└────────┬────────┘
         │ RPC calls
         ↓
┌─────────────────┐
│  ServidorRPC    │
└────────┬────────┘
         │ uses
         ↓
┌─────────────────┐      ┌──────────────────┐
│PlanificadorFIFO │ ←───→│    Proceso       │
└────────┬────────┘      └──────────────────┘
         │ uses
         ├────────────────────┬────────────────┐
         ↓                    ↓                ↓
┌─────────────────┐  ┌─────────────┐  ┌──────────────┐
│GeneradorReportes│  │GraficadorGan│  │Estadísticas  │
└─────────────────┘  └─────────────┘  └──────────────┘
```

---

## 📈 Métricas y Análisis

El sistema proporciona:
- **Tiempo de espera promedio** por cliente y global
- **Tiempo de respuesta promedio**
- **Penalización promedio** (ideal ≈ 1.0)
- **Throughput** del sistema (procesos/segundo)
- **Distribución de carga** entre clientes
- **Análisis de equidad**

---

## 🛡️ Robustez

### Manejo de Errores
- ✅ Servidor no disponible
- ✅ Timeout en comunicación
- ✅ Entrada inválida del usuario
- ✅ Cliente desconectado inesperadamente
- ✅ Recursos de red no disponibles
- ✅ Concurrencia entre hilos
- ✅ Estado inconsistente del sistema

### Recuperación
- Reintentos automáticos con backoff
- Limpieza de recursos
- Mensajes claros al usuario
- Logging de errores
- Terminación ordenada

---

## 💡 Casos de Uso

### Académico
- Demostración de planificación FIFO
- Análisis de métricas de rendimiento
- Comparación con otros algoritmos (SJF, Round Robin)
- Estudio de sistemas distribuidos

### Práctico
- Simulación de servidores de tareas
- Análisis de colas de procesos
- Benchmarking de sistemas
- Pruebas de red

---

## 🎯 Próximos Pasos Sugeridos

1. **Experimentar** con diferentes configuraciones
2. **Analizar** las métricas generadas
3. **Comparar** rendimiento con distintos números de procesos
4. **Probar** en red con múltiples computadoras
5. **Modificar** tiempos de CPU para casos específicos
6. **Estudiar** el código para entender la implementación
7. **Extender** con nuevas funcionalidades (opcional)

---

## 📚 Referencias y Recursos

### Documentación Incluida
- `README.md` - Guía completa del proyecto
- `EXCEPCIONES.md` - Manejo de excepciones detallado
- `GUIA_RAPIDA.md` - Inicio rápido con ejemplos

### Tecnologías Utilizadas
- Java 8+
- Apache XML-RPC 3.1.3
- Networking (sockets, RPC)
- Concurrencia (threads, locks)
- Serialización XML

---

## ✨ Características Destacadas

### 🎨 Interfaz de Usuario
- Output con colores y símbolos
- Tablas bien formateadas
- Gráficos en ASCII art
- Mensajes claros e informativos

### 🔧 Facilidad de Uso
- Scripts de compilación automáticos
- Detección automática de IPs
- Configuración interactiva
- Modo automático para pruebas rápidas

### 📊 Reportes Completos
- Todas las tablas solicitadas
- Métricas adicionales útiles
- Visualizaciones gráficas
- Análisis de equidad

### 🌐 Red Multi-Equipo
- Funciona en LAN
- Persistencia por IP
- Reconexión automática
- Estadísticas acumuladas

---

## ⚠️ Requisitos del Sistema

### Mínimos
- Java JDK 8 o superior
- 512 MB RAM
- 50 MB espacio en disco
- Red local (opcional, para multi-PC)

### Recomendados
- Java JDK 11 o superior
- 1 GB RAM
- Sistema operativo: Windows/Linux/Mac
- Red estable para multi-PC

---

## 🤝 Soporte

### Documentación
Lee los 3 archivos de documentación incluidos:
1. `README.md` - Guía principal
2. `EXCEPCIONES.md` - Excepciones
3. `GUIA_RAPIDA.md` - Ejemplos prácticos

### Solución de Problemas
Consulta la sección "Solución de Problemas" en `README.md` y `GUIA_RAPIDA.md`

---

## 🎓 Conclusión

Has recibido un **sistema completo, documentado y funcional** de planificación FIFO distribuida que cumple con **todos los requisitos del proyecto**:

✅ Implementación de algoritmo FIFO  
✅ Comunicación RPC entre procesos  
✅ Todas las tablas solicitadas  
✅ Gráficas visuales  
✅ Interactividad (pregunta cantidad de procesos)  
✅ Resumen en cliente  
✅ Resumen completo en servidor  
✅ Conexión entre múltiples computadoras  
✅ Manejo robusto de excepciones  
✅ Documentación completa

El proyecto está **listo para usar, compilar y ejecutar**. ¡Disfrútalo! 🚀

---

**Fecha de creación:** 22 de Octubre, 2025  
**Versión:** 1.0  
**Total de archivos:** 11 (7 Java + 3 docs + 2 scripts)  
**Líneas de código:** ~2,500+  
**Documentación:** ~15,000 palabras