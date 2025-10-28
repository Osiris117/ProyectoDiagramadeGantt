# 🚀 Guía de Inicio Rápido - Sistema FIFO-RPC

## ⚡ Inicio Rápido (5 minutos)

### Requisitos Previos
- ✅ Java JDK 8 o superior instalado
- ✅ Apache XML-RPC 3.1.3 (descargar de [aquí](https://archive.apache.org/dist/ws/xmlrpc/))
- ✅ 2 o más terminales (o computadoras para red)

---

## 📥 PASO 1: Preparar el Proyecto

### 1.1 Descargar XML-RPC

```bash
# Opción 1: Descargar manualmente
wget https://archive.apache.org/dist/ws/xmlrpc/apache-xmlrpc-3.1.3-bin.tar.gz
tar -xzf apache-xmlrpc-3.1.3-bin.tar.gz

# Opción 2: Usar Maven (si tienes)
mvn dependency:get -Dartifact=org.apache.xmlrpc:xmlrpc-client:3.1.3
```

### 1.2 Colocar JARs en el directorio del proyecto

Archivos necesarios:
```
proyecto/
├── xmlrpc-client-3.1.3.jar
├── xmlrpc-common-3.1.3.jar
├── xmlrpc-server-3.1.3.jar
├── ws-commons-util-1.0.2.jar
└── (archivos .java del proyecto)
```

---

## 🔧 PASO 2: Compilar

### Linux/Mac:
```bash
chmod +x ejecutar.sh
./ejecutar.sh compilar
```

### Windows:
```cmd
ejecutar.bat compilar
```

### Manual (cualquier OS):
```bash
# Linux/Mac
javac -cp ".:xmlrpc-*.jar:ws-commons-util-*.jar" *.java

# Windows
javac -cp ".;xmlrpc-*.jar;ws-commons-util-*.jar" *.java
```

**Resultado esperado:**
```
📦 Compilando proyecto...
✅ Compilación exitosa
```

---

## 🚀 PASO 3: Ejecutar

### Escenario A: Todo en la Misma Computadora

#### Terminal 1 - Servidor
```bash
./ejecutar.sh servidor
# O en Windows: ejecutar.bat servidor
```

**Output del Servidor:**
```
████████████████████████████████████████████████████████████████████████████████
█                                                                              █
█        🚀 SERVIDOR RPC - PLANIFICADOR FIFO DE PROCESOS                      █
█                                                                              █
████████████████████████████████████████████████████████████████████████████████

⏳ Iniciando servidor en puerto 8080...
✅ Servidor iniciado correctamente.

════════════════════════════════════════════════════════════════════════════════
              🌐 DIRECCIONES PARA CONECTAR CLIENTES
════════════════════════════════════════════════════════════════════════════════

🌐 IPs disponibles:
   [LOCAL] 127.0.0.1
   [RED] 192.168.1.100

💡 Los clientes deben usar:
   • Misma PC: 'localhost' o '127.0.0.1'
   • Otra PC: '192.168.1.100'

════════════════════════════════════════════════════════════════════════════════
      🟢 SERVIDOR ACTIVO - Esperando conexiones...
════════════════════════════════════════════════════════════════════════════════

⏸️  Presiona ENTER cuando estés listo para INICIAR la planificación
   (Los clientes pueden conectarse antes de iniciar)
```

#### Terminal 2 - Cliente 1
```bash
./ejecutar.sh cliente
# O en Windows: ejecutar.bat cliente
```

**Interacción:**
```
══════════════════════════════════════════════════════════════════════
       🖥️ CLIENTE RPC - PLANIFICADOR FIFO
══════════════════════════════════════════════════════════════════════

🔗 IP del Servidor (localhost o IP): localhost
🆔 Tu identificador de cliente (ej: C1, C2, C3): C1
📊 ¿Cuántos procesos quieres enviar? (1-50): 5

⚙️  CONFIGURACIÓN DE PROCESOS:
   1. Automático (tiempos aleatorios)
   2. Manual (ingresar cada tiempo)
Selecciona modo (1 o 2): 1

🎲 Generando tiempos aleatorios para los procesos...
✅ Tiempos generados automáticamente.

══════════════════════════════════════════════════════════════════════
🚀 Iniciando cliente...
══════════════════════════════════════════════════════════════════════

🔌 Conectando al servidor http://localhost:8080/...
🌐 Tu IP: 192.168.1.105
✅ Conectado exitosamente como Cliente C1
ℹ️  Primera conexión desde esta IP

⏳ Esperando que el servidor inicie la planificación...
```

#### Terminal 3 - Cliente 2
```bash
./ejecutar.sh cliente
```

**Configuración:**
```
🔗 IP del Servidor: localhost
🆔 Tu identificador: C2
📊 ¿Cuántos procesos?: 3
⚙️  Configuración: 1 (Automático)
```

#### Volver al Servidor (Terminal 1)

En el servidor verás:
```
══════════════════════════════════════════════════════════════════════
🆕 NUEVO CLIENTE: C1 [IP: 192.168.1.105] [14:30:15.123]
══════════════════════════════════════════════════════════════════════

┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌
👥 CLIENTES ACTIVOS: 1
   • C1 [IP: 192.168.1.105]
└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└

══════════════════════════════════════════════════════════════════════
🆕 NUEVO CLIENTE: C2 [IP: 192.168.1.105] [14:30:20.456]
══════════════════════════════════════════════════════════════════════

┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌
👥 CLIENTES ACTIVOS: 2
   • C1 [IP: 192.168.1.105]
   • C2 [IP: 192.168.1.105]
└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└
```

Ahora **presiona ENTER** en el servidor:

```
════════════════════════════════════════════════════════════════════════
🎬 INICIANDO PLANIFICACIÓN FIFO con 2 cliente(s) conectado(s)
════════════════════════════════════════════════════════════════════════

████████████████████████████████████████████████████████████████████████
█                                                                      █
█      🚦 PLANIFICACIÓN FIFO INICIADA - ACEPTANDO PROCESOS            █
█                                                                      █
████████████████████████████████████████████████████████████████████████
```

Los clientes comenzarán a enviar procesos:

**Cliente 1:**
```
🚦 La planificación ha iniciado. Enviando procesos...

┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌
✅ Proceso 1/5 enviado - Posición en cola: 1
   Tiempo CPU: 2.50 s
└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└

┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌┌
✅ Proceso 2/5 enviado - Posición en cola: 2
   Tiempo CPU: 3.20 s
└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└└
```

**Servidor procesando:**
```
▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶
🔄 EJECUTANDO: P1_C1
   Cliente: C1 | Tiempo CPU: 2.50 s
   Inicio: 14:30:25.789
▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶▶

[... 2.5 segundos después ...]

✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓
✅ COMPLETADO: P1_C1
   Tiempo de espera: 0.10 s
   Tiempo de respuesta: 2.60 s
   Penalización: 1.04
   Fin: 14:30:28.289
✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓✓
```

---

## 📊 PASO 4: Ver Reportes

Cuando todos los procesos terminen, presiona ENTER en el servidor para ver el reporte completo:

```
════════════════════════════════════════════════════════════════════════════════
                    📊 DIAGRAMA DE GANTT - FIFO
════════════════════════════════════════════════════════════════════════════════

⏱️  Tiempo base: 14:30:25.789
⏱️  Duración total: 15.5 segundos
📏 Escala: ~0.26 segundos por carácter

Proceso         │ Línea de Tiempo (0 → 15.5s)
────────────────┼──────────────────────────────────────────────────────────────
P1_C1           │ ███████████                                         │ E:0.1s P:1.04
P2_C1           │ ░          ████████████                             │ E:2.6s P:1.81
P3_C2           │ ░                     ███████                        │ E:5.8s P:2.45
P4_C1           │ ░                            ██████                  │ E:8.2s P:2.64
P5_C2           │ ░                                  ████████          │ E:9.1s P:2.73
```

**Tabla de Resumen de Procesos:**
```
════════════════════════════════════════════════════════════════════════════════
                        📋 TABLA DE RESUMEN DE PROCESOS
════════════════════════════════════════════════════════════════════════════════
Proceso         Cliente         Tiempo Petición      Tiempo Asignación    Tiempo Término
────────────────────────────────────────────────────────────────────────────────────────
P1_C1           C1              14:30:25.789         14:30:25.889         14:30:28.289
P2_C1           C1              14:30:25.990         14:30:28.289         14:30:31.489
P3_C2           C2              14:30:26.123         14:30:31.489         14:30:33.689
...
```

**Estadísticas Globales:**
```
════════════════════════════════════════════════════════════════════════════════
                            📈 ESTADÍSTICAS GLOBALES
════════════════════════════════════════════════════════════════════════════════
Total de procesos:                       8
Tiempo CPU total:                        25.30 s
Tiempo CPU promedio:                     3.16 s
────────────────────────────────────────────────────────────────────────────────
Tiempo de espera total:                  38.50 s
Tiempo de espera promedio:               4.81 s
────────────────────────────────────────────────────────────────────────────────
Tiempo de respuesta promedio:            7.97 s
Penalización promedio:                   2.52
────────────────────────────────────────────────────────────────────────────────
Tiempo total del sistema:                26.45 s
Throughput:                              0.302 procesos/s
════════════════════════════════════════════════════════════════════════════════
```

---

## 🌐 Escenario B: Múltiples Computadoras

### PC 1 (Servidor) - 192.168.1.100
```bash
./ejecutar.sh servidor
```

Anotar la IP mostrada en "RED: xxx.xxx.xxx.xxx"

### PC 2 (Cliente)
```bash
./ejecutar.sh cliente
```

**Configuración:**
```
🔗 IP del Servidor: 192.168.1.100
🆔 Tu identificador: PC2_Cliente
📊 ¿Cuántos procesos?: 10
```

### PC 3 (Cliente)
```bash
./ejecutar.sh cliente
```

**Configuración:**
```
🔗 IP del Servidor: 192.168.1.100
🆔 Tu identificador: PC3_Cliente
📊 ¿Cuántos procesos?: 8
```

---

## 🐛 Solución de Problemas Comunes

### Error: "javac: command not found"
```bash
# Verificar instalación de Java
java -version
javac -version

# Si no está instalado:
# Ubuntu/Debian
sudo apt install default-jdk

# macOS
brew install openjdk

# Windows: Descargar de oracle.com
```

### Error: "Connection refused"
**Causa:** Servidor no está corriendo
**Solución:**
1. Verificar que el servidor esté activo
2. Verificar que el puerto 8080 esté libre:
   ```bash
   # Linux/Mac
   lsof -i :8080
   
   # Windows
   netstat -ano | findstr :8080
   ```

### Error: "ClassNotFoundException"
**Causa:** JARs de XML-RPC no están en el classpath
**Solución:**
1. Verificar que los JARs estén en el directorio
2. Usar el script ejecutar.sh/ejecutar.bat
3. Verificar classpath manualmente

### Error: "No se puede conectar desde otra PC"
**Causa:** Firewall bloqueando puerto
**Solución:**
```bash
# Linux
sudo ufw allow 8080/tcp

# Windows (como administrador)
netsh advfirewall firewall add rule name="FIFO-RPC" dir=in action=allow protocol=TCP localport=8080
```

---

## 📚 Comandos Útiles

### Ver procesos Java en ejecución
```bash
# Linux/Mac
ps aux | grep java

# Windows
tasklist | findstr java
```

### Matar servidor si se quedó colgado
```bash
# Linux/Mac
killall java

# Windows
taskkill /F /IM java.exe
```

### Verificar conectividad de red
```bash
ping [IP_SERVIDOR]
telnet [IP_SERVIDOR] 8080
```

---

## ✅ Checklist de Ejecución Exitosa

- [ ] Java JDK instalado y en PATH
- [ ] JARs de XML-RPC en el directorio del proyecto
- [ ] Proyecto compilado sin errores
- [ ] Servidor iniciado y mostrando IPs
- [ ] Al menos un cliente conectado
- [ ] Planificación iniciada en el servidor (ENTER)
- [ ] Clientes enviando procesos
- [ ] Procesos ejecutándose en orden FIFO
- [ ] Reportes generados al finalizar

---

## 🎯 Próximos Pasos

1. Experimenta con diferentes números de procesos
2. Prueba con tiempos de CPU variados (manual)
3. Conecta desde múltiples computadoras
4. Observa cómo varía la penalización
5. Analiza el diagrama de Gantt
6. Compara estadísticas entre clientes

---

## 💡 Tips

- **Usa modo automático** para pruebas rápidas
- **Usa modo manual** para casos específicos
- **Inicia varios clientes** antes de iniciar la planificación
- **Observa la cola** en tiempo real en el servidor
- **Los reportes** son muy completos, tómate tiempo para analizarlos
- **Experimenta** con diferentes escenarios

---

¡Disfruta explorando el planificador FIFO! 🚀