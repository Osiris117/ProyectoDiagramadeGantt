# 🛡️ Manejo de Excepciones en el Sistema FIFO-RPC

## 📋 Índice de Excepciones

Este documento detalla todas las excepciones manejadas en el sistema de planificación FIFO distribuido, incluyendo:
- Causa de la excepción
- Dónde se maneja
- Estrategia de recuperación
- Mensajes al usuario

---

## 1. EXCEPCIONES DE CONECTIVIDAD

### 1.1 ConnectException
**Clase:** `java.net.ConnectException`

**Causa:** El servidor no está disponible o no está escuchando en el puerto especificado.

**Ubicación:** `ClienteRPC.conectarAlServidor()`

**Manejo:**
```java
try {
    Boolean exito = (Boolean) client.execute("PlanificadorFIFO.conectarCliente", params);
} catch (ConnectException e) {
    System.err.println("❌ Error: Servidor no disponible");
    System.err.println("💡 Verifica que el servidor esté corriendo");
}
```

**Mensaje al Usuario:**
```
❌ Error al conectar: Connection refused
💡 Verifica que:
   • El servidor esté corriendo
   • La IP sea correcta
   • El firewall permita el puerto 8080
```

**Estrategia de Recuperación:**
- Terminar ejecución del cliente
- Mostrar instrucciones claras
- Sugerir verificación de configuración

---

### 1.2 SocketTimeoutException
**Clase:** `java.net.SocketTimeoutException`

**Causa:** La conexión al servidor excedió el tiempo límite configurado.

**Ubicación:** `ClienteRPC` durante llamadas RPC

**Configuración de Timeouts:**
```java
private static final int CONNECTION_TIMEOUT = 5000;  // 5 segundos
private static final int REPLY_TIMEOUT = 15000;      // 15 segundos
```

**Manejo:**
```java
try {
    client.execute("PlanificadorFIFO.enviarProceso", params);
} catch (SocketTimeoutException e) {
    System.err.println("⚠️ Timeout en conexión, reintentando...");
    Thread.sleep(1000);
    // Reintentar operación
}
```

**Mensaje al Usuario:**
```
⚠️ Timeout en petición, reintentando...
```

**Estrategia de Recuperación:**
- Esperar 1 segundo
- Reintentar la operación
- Máximo 3 reintentos
- Si falla, notificar y continuar

---

### 1.3 UnknownHostException
**Clase:** `java.net.UnknownHostException`

**Causa:** La dirección IP o hostname proporcionado no puede ser resuelto.

**Ubicación:** `ClienteRPC` al crear configuración

**Manejo:**
```java
try {
    config.setServerURL(new URL(serverUrl));
} catch (UnknownHostException e) {
    System.err.println("❌ Error: Host no encontrado: " + serverUrl);
    System.err.println("💡 Verifica la dirección IP o hostname");
}
```

**Mensaje al Usuario:**
```
❌ Error: Host no encontrado
💡 Verifica que la dirección IP sea correcta
```

**Estrategia de Recuperación:**
- Terminar ejecución
- Solicitar verificación de IP/hostname

---

## 2. EXCEPCIONES DE RPC

### 2.1 XmlRpcException
**Clase:** `org.apache.xmlrpc.XmlRpcException`

**Causa:** Error durante la llamada RPC (timeout, formato incorrecto, método no encontrado).

**Ubicación:** Todas las llamadas `client.execute()`

**Manejo:**
```java
try {
    Integer resultado = (Integer) client.execute("PlanificadorFIFO.enviarProceso", params);
} catch (XmlRpcException e) {
    System.err.printf("⚠️ Timeout o error RPC: %s%n", e.getMessage());
    return -999; // Código de error
}
```

**Tipos de XmlRpcException:**

#### 2.1.1 Timeout RPC
**Mensaje:** "Read timed out" o "Connection timed out"
**Causa:** Respuesta del servidor tardó más de REPLY_TIMEOUT
**Recuperación:** Reintentar con backoff

#### 2.1.2 Método no encontrado
**Mensaje:** "No such method: ..."
**Causa:** Error en el nombre del método RPC
**Recuperación:** Log de error, terminar ejecución

#### 2.1.3 Parámetros incorrectos
**Mensaje:** "Invalid method parameters"
**Causa:** Tipo o número de parámetros incorrecto
**Recuperación:** Log de error, terminar ejecución

**Estrategia General:**
- Capturar específicamente
- Diferenciar tipos de error
- Reintentar solo para timeouts
- Errores de programación: terminar

---

## 3. EXCEPCIONES DE VALIDACIÓN

### 3.1 NumberFormatException
**Clase:** `java.lang.NumberFormatException`

**Causa:** Usuario ingresa texto cuando se espera un número.

**Ubicación:** `ClienteRPC.main()` al solicitar inputs

**Manejo:**
```java
try {
    numProcesos = Integer.parseInt(scanner.nextLine().trim());
} catch (NumberFormatException e) {
    System.out.println("⚠️ Por favor ingresa un número válido.");
    numProcesos = 0; // Forzar nueva iteración
}
```

**Mensaje al Usuario:**
```
⚠️ Por favor ingresa un número válido.
```

**Estrategia de Recuperación:**
- Mostrar mensaje de error amigable
- Solicitar entrada nuevamente
- Bucle hasta obtener entrada válida

---

### 3.2 IllegalArgumentException
**Clase:** `java.lang.IllegalArgumentException`

**Causa:** Parámetro fuera del rango permitido (ej: número de procesos negativo).

**Ubicación:** Validaciones en `ClienteRPC` y `PlanificadorFIFO`

**Manejo:**
```java
if (numProcesos <= 0 || numProcesos > 50) {
    System.out.println("⚠️ Por favor ingresa un número entre 1 y 50.");
    numProcesos = 0;
}
```

**Mensaje al Usuario:**
```
⚠️ Por favor ingresa un número entre 1 y 50.
```

**Estrategia de Recuperación:**
- Validación previa antes de lanzar excepción
- Solicitar entrada nuevamente
- Mostrar rango válido

---

## 4. EXCEPCIONES DE ESTADO DEL SISTEMA

### 4.1 Planificación No Iniciada
**Código de Error:** `-1`

**Causa:** Cliente intenta enviar proceso antes de que el servidor inicie la planificación.

**Ubicación:** `PlanificadorFIFO.enviarProceso()`

**Manejo:**
```java
if (!planificacionIniciada) {
    return -1; // Código: planificación no iniciada
}
```

**En el Cliente:**
```java
if (resultado == -1) {
    System.out.println("⏳ Esperando inicio del conteo...");
    // Esperar y reintentar
}
```

**Mensaje al Usuario:**
```
⏳ Esperando que el servidor inicie la planificación...
```

**Estrategia de Recuperación:**
- Esperar 1 segundo
- Reintentar automáticamente
- Continuar hasta que planificación inicie

---

### 4.2 Planificación Completada
**Código de Error:** `-2`

**Causa:** Cliente intenta enviar proceso después de que la planificación finalizó.

**Ubicación:** `PlanificadorFIFO.enviarProceso()`

**Manejo:**
```java
if (planificacionCompletada) {
    return -2; // Código: planificación ya completada
}
```

**En el Cliente:**
```java
if (posicion == -2) {
    System.err.println("⚠️ Planificación completada. No se pueden enviar más procesos.");
    break; // Terminar envío
}
```

**Mensaje al Usuario:**
```
⚠️ La planificación ya fue completada por el servidor.
```

**Estrategia de Recuperación:**
- Detener envío de procesos
- Mostrar resumen de lo enviado
- Terminar cliente ordenadamente

---

## 5. EXCEPCIONES DE CONCURRENCIA

### 5.1 Acceso Concurrente a Cola
**Clase:** Potencial `ConcurrentModificationException`

**Causa:** Múltiples hilos acceden simultáneamente a la cola de procesos.

**Prevención:**
```java
synchronized(lockCola) {
    colaEspera.offer(proceso);
    int posicion = colaEspera.size();
}
```

**Ubicación:** `PlanificadorFIFO`

**Estrategia:**
- Uso de locks explícitos (`Object lockCola`)
- Sincronización de métodos críticos
- No se lanza excepción, se previene

---

### 5.2 InterruptedException
**Clase:** `java.lang.InterruptedException`

**Causa:** Hilo es interrumpido durante sleep() o wait().

**Ubicación:** Múltiples hilos en servidor y cliente

**Manejo:**
```java
try {
    Thread.sleep(delay);
} catch (InterruptedException e) {
    System.err.println("⚠️ Operación interrumpida");
    Thread.currentThread().interrupt(); // Preservar estado
    break; // Terminar bucle
}
```

**Estrategia de Recuperación:**
- Preservar estado de interrupción
- Terminar operación actual limpiamente
- Liberar recursos
- No propagar a usuario final

---

## 6. EXCEPCIONES DE ENTRADA/SALIDA

### 6.1 IOException al Obtener IP
**Clase:** `java.io.IOException`

**Causa:** Error al obtener dirección IP local.

**Ubicación:** `ClienteRPC.obtenerIPLocal()` y `ServidorRPC.obtenerIpDeRed()`

**Manejo:**
```java
try {
    InetAddress ip = InetAddress.getLocalHost();
    return ip.getHostAddress();
} catch (Exception e) {
    return "unknown"; // Valor por defecto
}
```

**Estrategia de Recuperación:**
- Usar valor por defecto "unknown"
- No es crítico, continuar ejecución
- Log interno del error

---

### 6.2 SocketException en Interfaces de Red
**Clase:** `java.net.SocketException`

**Causa:** Error al enumerar interfaces de red.

**Ubicación:** `ServidorRPC.obtenerTodasLasIPs()`

**Manejo:**
```java
try {
    Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
    // ... procesar interfaces
} catch (SocketException e) {
    System.err.println("⚠️ Error al obtener interfaces de red");
    // Continuar con IP por defecto
}
```

**Estrategia de Recuperación:**
- Mostrar advertencia
- Usar IP localhost como fallback
- No afecta funcionalidad principal

---

## 7. EXCEPCIONES DE RECURSOS

### 7.1 NullPointerException
**Clase:** `java.lang.NullPointerException`

**Prevención:** Validación de nulls antes de uso

**Ejemplo:**
```java
if (resultado != null && resultado instanceof Map) {
    @SuppressWarnings("unchecked")
    Map<String, Object> stats = (Map<String, Object>) resultado;
    // ... usar stats
} else {
    // Manejar caso null
    System.out.println("ℹ️ Primera conexión desde esta IP");
}
```

**Estrategia:**
- Validación defensiva
- Checks de null explícitos
- Valores por defecto seguros

---

### 7.2 OutOfMemoryError
**Clase:** `java.lang.OutOfMemoryError`

**Prevención:**
- Límite de procesos por cliente (50)
- Limpieza de objetos completados
- No mantener referencias innecesarias

**Si Ocurre:**
```java
try {
    // Operación intensiva
} catch (OutOfMemoryError e) {
    System.err.println("❌ Error crítico: Memoria insuficiente");
    System.err.println("💡 Reduce el número de procesos");
    System.exit(1);
}
```

---

## 8. EXCEPCIONES PERSONALIZADAS

### 8.1 Códigos de Error del Sistema

| Código | Significado | Acción |
|--------|-------------|--------|
| `-1` | Planificación no iniciada | Esperar y reintentar |
| `-2` | Planificación completada | Terminar cliente |
| `-999` | Error general RPC | Reintentar o abortar |
| `> 0` | Posición en cola (éxito) | Continuar |

---

## 9. RESUMEN DE ESTRATEGIAS

### Estrategia por Tipo de Error

| Tipo de Error | Estrategia | Notificar Usuario |
|---------------|-----------|-------------------|
| **Conectividad** | Reintentos con backoff | ✅ Sí |
| **Timeout RPC** | Reintentar 3 veces | ✅ Sí |
| **Validación** | Solicitar nueva entrada | ✅ Sí |
| **Estado** | Esperar o terminar | ✅ Sí |
| **Concurrencia** | Prevenir con locks | ❌ No |
| **I/O No crítico** | Usar valores default | ⚠️ Warning |
| **Recursos** | Prevenir proactivamente | ✅ Si ocurre |

---

## 10. MEJORES PRÁCTICAS IMPLEMENTADAS

### ✅ Try-Catch Específico
```java
// ✅ BUENO
try {
    // código
} catch (XmlRpcException e) {
    // manejo específico
} catch (IOException e) {
    // manejo específico
}

// ❌ MALO
try {
    // código
} catch (Exception e) {
    // manejo genérico - se pierde contexto
}
```

### ✅ Mensajes Informativos
```java
System.err.println("❌ Error: " + e.getMessage());
System.err.println("💡 Verifica que el servidor esté corriendo");
```

### ✅ Logs Internos
```java
// Para debugging
if (debug) {
    e.printStackTrace();
}
```

### ✅ Liberación de Recursos
```java
finally {
    scanner.close();
    webServer.shutdown();
}
```

### ✅ Validación Preventiva
```java
if (numProcesos <= 0 || numProcesos > 50) {
    // Prevenir antes de que cause problema
}
```

---

## 11. TESTING DE EXCEPCIONES

### Casos de Prueba Recomendados

1. **Servidor no disponible**: Iniciar cliente sin servidor
2. **IP incorrecta**: Usar IP inexistente
3. **Entrada inválida**: Ingresar texto en lugar de números
4. **Timeout**: Simular red lenta
5. **Múltiples clientes**: Verificar concurrencia
6. **Desconexión abrupta**: Cerrar cliente durante ejecución
7. **Firewall**: Bloquear puerto 8080
8. **Procesos excesivos**: Intentar enviar >50 procesos

---

## 📚 Referencias

- [Java Exception Handling Best Practices](https://docs.oracle.com/javase/tutorial/essential/exceptions/)
- [Apache XML-RPC Documentation](https://ws.apache.org/xmlrpc/)
- [Concurrent Programming in Java](https://docs.oracle.com/javase/tutorial/essential/concurrency/)

---

**Conclusión**: El sistema implementa manejo robusto de excepciones en todos los puntos críticos, asegurando:
- ✅ Experiencia de usuario clara
- ✅ Recuperación automática cuando es posible
- ✅ Terminación ordenada en casos no recuperables
- ✅ Mensajes informativos y accionables
- ✅ Preservación de datos e integridad del sistema