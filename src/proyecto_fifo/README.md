# 🚀 Sistema de Planificación FIFO Distribuido con RPC

## 📋 Descripción del Proyecto

Sistema distribuido de planificación de procesos que implementa el algoritmo **FIFO (First In First Out)** utilizando XML-RPC como mecanismo de comunicación. El sistema permite a múltiples clientes enviar procesos que son ejecutados en orden de llegada por el servidor, siguiendo una **política de planificación NO APROPIATIVA**.

### 🎯 Características Principales

- ✅ Planificación FIFO (First In First Out)
- ✅ Comunicación mediante XML-RPC
- ✅ Soporte para múltiples clientes simultáneos
- ✅ Conexión entre diferentes computadoras en red
- ✅ Persistencia de estadísticas por IP
- ✅ Visualización en tiempo real de la cola de procesos
- ✅ Generación de reportes completos con todas las métricas
- ✅ Gráficos de Gantt en consola
- ✅ Manejo robusto de excepciones
- ✅ Resúmenes detallados por cliente y globales

## 📊 Parámetros y Métricas

### Parámetros Medidos

| Parámetro | Símbolo | Descripción |
|-----------|---------|-------------|
| **Tiempo de CPU** | `t` | Tiempo de ejecución del proceso |
| **Tiempo de Creación** | `C` | Tiempo que tarda proceso Nuevo → Listo |
| **Tiempo de Espera** | `E` | Tiempo del proceso en estado Listo |
| **Tiempo de Finalización** | `F` | Tiempo total para completar el proceso |
| **Penalización** | `P` | Proporción del tiempo de respuesta |

### Fórmulas

```
Finalización:   F = t + E
Espera:         E = F - t  
Penalización:   P = F / t
```

## 🗂️ Estructura del Proyecto

```
.
├── Proceso.java              # Clase que representa un proceso
├── PlanificadorFIFO.java     # Núcleo del planificador FIFO
├── GeneradorReportes.java    # Genera tablas y reportes
├── GraficadorGantt.java      # Genera gráficos de Gantt
├── ServidorRPC.java          # Servidor RPC del planificador
├── ClienteRPC.java           # Cliente RPC para enviar procesos
└── README.md                 # Este archivo
```

## 📦 Dependencias

El proyecto requiere la biblioteca **Apache XML-RPC**. Puedes descargarla desde:

- [Apache XML-RPC 3.1.3](https://archive.apache.org/dist/ws/xmlrpc/apache-xmlrpc-3.1.3-bin.tar.gz)

Archivos JAR necesarios:
- `xmlrpc-client-3.1.3.jar`
- `xmlrpc-common-3.1.3.jar`
- `xmlrpc-server-3.1.3.jar`
- `ws-commons-util-1.0.2.jar`

## 🔧 Compilación

### Opción 1: Compilar con classpath manual

```bash
# Compilar todas las clases
javac -cp ".:xmlrpc-client-3.1.3.jar:xmlrpc-common-3.1.3.jar:xmlrpc-server-3.1.3.jar:ws-commons-util-1.0.2.jar" *.java
```

### Opción 2: Compilar individualmente

```bash
# En Windows
javac -cp ".;xmlrpc-client-3.1.3.jar;xmlrpc-common-3.1.3.jar;xmlrpc-server-3.1.3.jar;ws-commons-util-1.0.2.jar" *.java

# En Linux/Mac
javac -cp ".:xmlrpc-client-3.1.3.jar:xmlrpc-common-3.1.3.jar:xmlrpc-server-3.1.3.jar:ws-commons-util-1.0.2.jar" *.java
```

## 🚀 Ejecución

### 1️⃣ Iniciar el Servidor

```bash
# Windows
java -cp ".;xmlrpc-client-3.1.3.jar;xmlrpc-common-3.1.3.jar;xmlrpc-server-3.1.3.jar;ws-commons-util-1.0.2.jar" ServidorRPC

# Linux/Mac
java -cp ".:xmlrpc-client-3.1.3.jar:xmlrpc-common-3.1.3.jar:xmlrpc-server-3.1.3.jar:ws-commons-util-1.0.2.jar" ServidorRPC
```

El servidor mostrará:
- ✅ IPs disponibles para conexión
- 🟢 Estado de servidor activo
- ⏸️ Instrucciones para iniciar la planificación

### 2️⃣ Conectar Clientes

En otra terminal (o en otra computadora):

```bash
# Windows
java -cp ".;xmlrpc-client-3.1.3.jar;xmlrpc-common-3.1.3.jar;xmlrpc-server-3.1.3.jar;ws-commons-util-1.0.2.jar" ClienteRPC

# Linux/Mac
java -cp ".:xmlrpc-client-3.1.3.jar:xmlrpc-common-3.1.3.jar:xmlrpc-server-3.1.3.jar:ws-commons-util-1.0.2.jar" ClienteRPC
```

El cliente te solicitará:
1. **IP del servidor** (localhost para misma PC, o IP de red para otra PC)
2. **Identificador del cliente** (ej: C1, C2, C3)
3. **Número de procesos** a enviar (1-50)
4. **Modo de configuración**:
    - Automático (tiempos aleatorios)
    - Manual (ingresar tiempo de cada proceso)

### 3️⃣ Flujo de Ejecución

1. Los clientes se conectan y esperan
2. En el servidor, presiona **ENTER** para iniciar la planificación
3. Los clientes comienzan a enviar procesos
4. El servidor procesa los procesos en orden FIFO
5. Cuando termines, presiona **ENTER** en el servidor para ver reportes

## 📊 Reportes Generados

El servidor genera automáticamente:

### 1. 📋 Tabla de Resumen de Procesos
Muestra nombre, tiempo de petición, asignación y término

### 2. ⚙️ Tabla de Procesos
Lista todos los procesos con tiempo de CPU y asignación

### 3. ⏳ Tabla de Tiempos de Espera
Calcula y muestra el tiempo de espera (E = F - t)

### 4. 🏁 Tabla de Tiempos de Finalización
Muestra tiempo de respuesta (F = t + E)

### 5. 📊 Tabla de Penalización
Calcula penalización (P = F / t) para cada proceso

### 6. 👥 Estadísticas por Cliente
Métricas individuales de cada cliente

### 7. 📈 Estadísticas Globales
Métricas del sistema completo

### 8. 📊 Diagrama de Gantt
Visualización gráfica de la ejecución de procesos

### 9. 📉 Gráficos Comparativos
- Tiempos promedio por cliente
- Comparación de métricas por proceso

## 🔌 Conexión entre Computadoras

### Para conectar desde otra PC:

1. **En el Servidor:**
    - Anota la IP mostrada en "RED: xxx.xxx.xxx.xxx"
    - Asegúrate de que el firewall permita conexiones en puerto 8080

2. **En el Cliente:**
    - Usa la IP del servidor cuando se solicite
    - Verifica conectividad con `ping [IP_SERVIDOR]`

3. **Configuración de Firewall (si es necesario):**
   ```bash
   # Windows
   netsh advfirewall firewall add rule name="XML-RPC Server" dir=in action=allow protocol=TCP localport=8080
   
   # Linux
   sudo ufw allow 8080/tcp
   ```

## ⚠️ Excepciones Manejadas

### 1. **Excepciones de Conexión**
- `java.net.ConnectException`: Servidor no disponible
- `java.net.SocketTimeoutException`: Timeout en conexión
- **Manejo**: Reintentos automáticos y mensajes informativos

### 2. **Excepciones de Timeout**
- `org.apache.xmlrpc.XmlRpcException`: Timeout en llamada RPC
- **Manejo**: Reintentos con backoff exponencial

### 3. **Excepciones de Validación**
- `NumberFormatException`: Entrada numérica inválida
- `IllegalArgumentException`: Parámetros fuera de rango
- **Manejo**: Solicitar entrada nuevamente

### 4. **Excepciones de Estado**
- Planificación no iniciada (código -1)
- Planificación completada (código -2)
- **Manejo**: Notificación al usuario y terminación ordenada

### 5. **Excepciones de Red**
- `java.net.UnknownHostException`: Host no encontrado
- **Manejo**: Verificación de IP y sugerencias al usuario

### 6. **Excepciones de Serialización**
- Errores en transmisión de objetos
- **Manejo**: Logs detallados y recuperación

### 7. **Excepciones de Concurrencia**
- Acceso concurrente a estructuras compartidas
- **Manejo**: Sincronización con locks y monitores

### 8. **Excepciones de Interrupción**
- `InterruptedException`: Hilo interrumpido
- **Manejo**: Limpieza de recursos y terminación ordenada

## 💡 Casos de Uso

### Caso 1: Ejecución Local (Misma PC)
```
1. Terminal 1: java ServidorRPC
2. Terminal 2: java ClienteRPC (IP: localhost, ID: C1)
3. Terminal 3: java ClienteRPC (IP: localhost, ID: C2)
```

### Caso 2: Red Local (Múltiples PCs)
```
PC Servidor:
  1. java ServidorRPC
  2. Anotar IP mostrada (ej: 192.168.1.100)

PC Cliente 1:
  1. java ClienteRPC
  2. IP: 192.168.1.100
  3. ID: C1

PC Cliente 2:
  1. java ClienteRPC
  2. IP: 192.168.1.100
  3. ID: C2
```

## 🎓 Algoritmo FIFO

### Características

- **Política**: No apropiativa
- **Orden**: Primero en llegar, primero en ejecutarse
- **Ventajas**:
    - Simple de implementar
    - Justo (no hay inanición)
    - Predecible
- **Desventajas**:
    - Puede sufrir del "efecto convoy"
    - No considera prioridades
    - Tiempo de espera puede ser alto

### Funcionamiento

1. Los procesos se agregan a una cola en orden de llegada
2. El planificador toma el primer proceso de la cola
3. El proceso se ejecuta completamente (no apropiativo)
4. Cuando termina, se toma el siguiente proceso de la cola
5. El proceso se repite hasta vaciar la cola

## 🔍 Monitoreo y Debug

### Mensajes del Servidor
- 🆕 Nuevo cliente conectado
- 🔄 Reconexión detectada
- 📥 Proceso recibido
- ▶️ Proceso en ejecución
- ✅ Proceso completado
- 📋 Estado de cola

### Mensajes del Cliente
- 🔌 Conectando al servidor
- ✅ Conectado exitosamente
- 📤 Proceso enviado
- 📊 Resumen de sesión

## 📈 Interpretación de Resultados

### Penalización (P)
- **P ≈ 1.0**: Excelente (casi sin espera)
- **P < 2.0**: Bueno (espera razonable)
- **P > 3.0**: Mejorable (mucha espera)

### Tiempo de Espera (E)
- Depende del número de procesos en cola
- Aumenta con procesos largos antes en la cola
- Indicador clave de eficiencia del sistema

## 🐛 Solución de Problemas

### Problema: "Connection refused"
**Solución**: Verificar que el servidor esté corriendo y el puerto 8080 esté disponible

### Problema: "Timeout en petición"
**Solución**: Verificar conexión de red, reducir número de procesos simultáneos

### Problema: "No se puede conectar desde otra PC"
**Solución**: Configurar firewall para permitir puerto 8080

### Problema: Procesos no se ejecutan
**Solución**: Presionar ENTER en el servidor para iniciar planificación

## 📝 Notas Adicionales

- El sistema mantiene estadísticas persistentes por IP
- Las reconexiones mantienen historial acumulado
- Los tiempos se miden en milisegundos internamente
- Se muestran en segundos para mejor legibilidad
- El sistema escala bien hasta ~50 procesos por cliente

## 👨‍💻 Autor y Licencia

Proyecto desarrollado para el curso de Sistemas Distribuidos.
Implementación de planificador FIFO con comunicación RPC.

---

¿Preguntas o problemas? Revisa la sección de solución de problemas o contacta al instructor. 🎓