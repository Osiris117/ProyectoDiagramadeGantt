package proyecto_fifo;


import java.util.*;
import java.util.concurrent.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Planificador FIFO (First In First Out) para gestión de procesos distribuidos.
 * Implementa política de planificación NO APROPIATIVA.
 */
public class PlanificadorFIFO {

    // Cola FIFO de procesos
    private final Queue<Proceso> colaEspera = new LinkedList<>();
    private final List<Proceso> procesosTerminados = new ArrayList<>();
    private Proceso procesoEnEjecucion = null;

    // Control de ejecución
    private volatile boolean planificacionIniciada = false;
    private volatile boolean planificacionCompletada = false;
    private final Object lockCola = new Object();
    private final Object lockEjecucion = new Object();

    // Gestión de clientes
    private final Set<String> clientesConectados = new HashSet<>();
    private final Map<String, String> idClienteToIP = new HashMap<>();
    private final Map<String, Long> ultimaActividad = new HashMap<>();

    // Estadísticas por cliente (IP)
    private final Map<String, EstadisticasCliente> estadisticasPorIP = new HashMap<>();

    // Configuración
    private static final long TIMEOUT_INACTIVIDAD = 10000; // 10 segundos
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    // Contador de procesos para generar nombres únicos
    private int contadorProcesos = 0;

    /**
     * Clase interna para estadísticas de cliente
     */
    public static class EstadisticasCliente {
        public String ultimoID;
        public String ipCliente;
        public int procesosEnviados = 0;
        public int procesosCompletados = 0;
        public int procesosEnCola = 0;
        public List<Proceso> procesosDelCliente = new ArrayList<>();
        public LocalDateTime ultimaActualizacion;

        public EstadisticasCliente(String ultimoID, String ipCliente) {
            this.ultimoID = ultimoID;
            this.ipCliente = ipCliente;
            this.ultimaActualizacion = LocalDateTime.now();
        }
    }

    /**
     * Conectar un cliente al planificador
     */
    public synchronized boolean conectarCliente(String idCliente, String ipCliente) {
        idClienteToIP.put(idCliente, ipCliente);

        boolean esNuevo = clientesConectados.add(idCliente);
        ultimaActividad.put(idCliente, System.currentTimeMillis());

        // Inicializar o actualizar estadísticas por IP
        if (!estadisticasPorIP.containsKey(ipCliente)) {
            estadisticasPorIP.put(ipCliente, new EstadisticasCliente(idCliente, ipCliente));
            System.out.println("═".repeat(70));
            System.out.printf("🆕 NUEVO CLIENTE: %s [IP: %s] [%s]%n",
                    idCliente, ipCliente, LocalDateTime.now().format(formatter));
            System.out.println("═".repeat(70));
        } else {
            EstadisticasCliente stats = estadisticasPorIP.get(ipCliente);
            String idAnterior = stats.ultimoID;
            stats.ultimoID = idCliente;
            stats.ultimaActualizacion = LocalDateTime.now();

            System.out.println("═".repeat(70));
            System.out.printf("🔄 RECONEXIÓN: %s (antes: %s) [IP: %s] [%s]%n",
                    idCliente, idAnterior, ipCliente, LocalDateTime.now().format(formatter));
            System.out.printf("📊 Procesos anteriores completados: %d%n", stats.procesosCompletados);
            System.out.println("═".repeat(70));
        }

        mostrarEstadoClientes();
        return true;
    }

    /**
     * Desconectar un cliente
     */
    public synchronized void desconectarCliente(String idCliente) {
        if (clientesConectados.remove(idCliente)) {
            String ip = idClienteToIP.get(idCliente);
            System.out.println("\n" + "─".repeat(70));
            System.out.printf("👋 Cliente desconectado: %s [IP: %s] [%s]%n",
                    idCliente, ip, LocalDateTime.now().format(formatter));
            System.out.println("─".repeat(70));

            ultimaActividad.remove(idCliente);
            mostrarEstadoClientes();
        }
    }

    /**
     * Enviar un proceso al planificador
     * @return Posición en la cola o código de error
     */
    public synchronized int enviarProceso(String idCliente, String ipCliente,
                                          long tiempoCPU, long tiempoCreacion) {

        // Verificar que la planificación haya iniciado
        if (!planificacionIniciada) {
            return -1; // Código: planificación no iniciada
        }

        if (planificacionCompletada) {
            return -2; // Código: planificación ya completada
        }

        // Actualizar actividad
        ultimaActividad.put(idCliente, System.currentTimeMillis());

        // Generar nombre único para el proceso
        String nombreProceso = String.format("P%d_%s", ++contadorProcesos, idCliente);

        // Crear el proceso
        Proceso proceso = new Proceso(nombreProceso, idCliente, ipCliente,
                tiempoCPU, tiempoCreacion);

        synchronized(lockCola) {
            // Agregar a la cola
            colaEspera.offer(proceso);
            int posicion = colaEspera.size();
            proceso.marcarComoListo(posicion);

            // Actualizar estadísticas
            EstadisticasCliente stats = estadisticasPorIP.get(ipCliente);
            if (stats != null) {
                stats.procesosEnviados++;
                stats.procesosEnCola++;
                stats.procesosDelCliente.add(proceso);
            }

            System.out.println("\n" + "┌".repeat(70));
            System.out.printf("📥 NUEVO PROCESO RECIBIDO: %s%n", nombreProceso);
            System.out.printf("   Cliente: %s | IP: %s%n", idCliente, ipCliente);
            System.out.printf("   Tiempo CPU: %.2f s | Posición en cola: %d%n",
                    tiempoCPU / 1000.0, posicion);
            System.out.printf("   Hora de llegada: %s%n", LocalDateTime.now().format(formatter));
            System.out.println("└".repeat(70));

            mostrarCola();

            // Notificar al hilo de ejecución
            lockEjecucion.notify();

            return posicion;
        }
    }

    /**
     * Iniciar la planificación FIFO
     */
    public void iniciarPlanificacion() {
        planificacionIniciada = true;
        System.out.println("\n" + "█".repeat(70));
        System.out.println("█" + " ".repeat(68) + "█");
        System.out.println("█      🚦 PLANIFICACIÓN FIFO INICIADA - ACEPTANDO PROCESOS      █");
        System.out.println("█" + " ".repeat(68) + "█");
        System.out.println("█".repeat(70) + "\n");

        // Iniciar hilo de ejecución de procesos
        new Thread(this::ejecutarProcesos).start();

        // Iniciar monitor de clientes inactivos
        new Thread(this::monitorearClientesInactivos).start();
    }

    /**
     * Hilo que ejecuta procesos de la cola FIFO
     */
    private void ejecutarProcesos() {
        while (!planificacionCompletada) {
            Proceso procesoActual = null;

            synchronized(lockCola) {
                if (!colaEspera.isEmpty()) {
                    procesoActual = colaEspera.poll();
                }
            }

            if (procesoActual != null) {
                ejecutarProceso(procesoActual);
            } else {
                // Esperar a que lleguen procesos
                synchronized(lockEjecucion) {
                    try {
                        lockEjecucion.wait(1000);
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
        }
    }

    /**
     * Ejecuta un proceso individual (simulación NO APROPIATIVA)
     */
    protected void ejecutarProceso(Proceso proceso) {
        synchronized(this) {
            procesoEnEjecucion = proceso;
        }

        System.out.println("\n" + "▶".repeat(70));
        System.out.println("🔄 EJECUTANDO: " + proceso.getNombreProceso());
        System.out.printf("   Cliente: %s | Tiempo CPU: %.2f s%n",
                proceso.getIdCliente(), proceso.getTiempoCPU() / 1000.0);
        System.out.printf("   Inicio: %s%n", LocalDateTime.now().format(formatter));
        System.out.println("▶".repeat(70));

        proceso.iniciarEjecucion();

        try {
            // Simular ejecución (NO APROPIATIVA - se ejecuta completamente)
            Thread.sleep(proceso.getTiempoCPU());
        } catch (InterruptedException e) {
            System.err.println("⚠️ Ejecución interrumpida: " + proceso.getNombreProceso());
        }

        proceso.finalizarEjecucion();

        synchronized(lockCola) {
            procesosTerminados.add(proceso);

            // Actualizar estadísticas
            String ip = proceso.getIpCliente();
            EstadisticasCliente stats = estadisticasPorIP.get(ip);
            if (stats != null) {
                stats.procesosCompletados++;
                stats.procesosEnCola--;
            }
        }

        System.out.println("\n" + "✓".repeat(70));
        System.out.println("✅ COMPLETADO: " + proceso.getNombreProceso());
        System.out.printf("   Tiempo de espera: %.2f s%n", proceso.getTiempoEspera() / 1000.0);
        System.out.printf("   Tiempo de respuesta: %.2f s%n", proceso.getTiempoRespuesta() / 1000.0);
        System.out.printf("   Penalización: %.2f%n", proceso.getPenalizacion());
        System.out.printf("   Fin: %s%n", LocalDateTime.now().format(formatter));
        System.out.println("✓".repeat(70));

        synchronized(this) {
            procesoEnEjecucion = null;
        }

        mostrarCola();
    }

    /**
     * Detener la planificación
     */
    public synchronized void detenerPlanificacion() {
        planificacionCompletada = true;
        System.out.println("\n" + "█".repeat(70));
        System.out.println("█" + " ".repeat(68) + "█");
        System.out.println("█         🛑 PLANIFICACIÓN DETENIDA - PROCESANDO COLA          █");
        System.out.println("█" + " ".repeat(68) + "█");
        System.out.println("█".repeat(70) + "\n");

        // Esperar a que termine el proceso actual
        if (procesoEnEjecucion != null) {
            System.out.println("⏳ Esperando que termine el proceso en ejecución...\n");
            while (procesoEnEjecucion != null) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }

        // Procesar procesos restantes en la cola
        if (!colaEspera.isEmpty()) {
            System.out.printf("⏳ Procesando %d proceso(s) restante(s) en la cola...\n\n",
                    colaEspera.size());

            while (!colaEspera.isEmpty()) {
                Proceso proceso = colaEspera.poll();
                if (proceso != null) {
                    ejecutarProceso(proceso);
                }
            }
        }

        System.out.println("\n✅ Todos los procesos han sido completados.\n");
    }

    /**
     * Monitorear clientes inactivos
     */
    private void monitorearClientesInactivos() {
        while (!planificacionCompletada) {
            try {
                Thread.sleep(5000);

                synchronized(this) {
                    long ahora = System.currentTimeMillis();
                    Iterator<Map.Entry<String, Long>> it = ultimaActividad.entrySet().iterator();

                    while (it.hasNext()) {
                        Map.Entry<String, Long> entry = it.next();
                        String idCliente = entry.getKey();
                        long ultimaVez = entry.getValue();

                        if (ahora - ultimaVez > TIMEOUT_INACTIVIDAD) {
                            String ip = idClienteToIP.get(idCliente);
                            System.out.println("\n⚠️ TIMEOUT: Cliente " + idCliente +
                                    " (IP: " + ip + ") inactivo por " +
                                    (TIMEOUT_INACTIVIDAD/1000) + "s\n");

                            clientesConectados.remove(idCliente);
                            it.remove();
                        }
                    }
                }
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    /**
     * Obtener número de clientes activos
     */
    public synchronized int obtenerNumClientesActivos() {
        return clientesConectados.size();
    }

    /**
     * Obtener estadísticas de un cliente por IP
     */
    public synchronized Map<String, Object> obtenerEstadisticasCliente(String ipCliente) {
        Map<String, Object> stats = new HashMap<>();

        EstadisticasCliente estCliente = estadisticasPorIP.get(ipCliente);
        if (estCliente != null) {
            stats.put("ultimoID", estCliente.ultimoID);
            stats.put("procesosEnviados", estCliente.procesosEnviados);
            stats.put("procesosCompletados", estCliente.procesosCompletados);
            stats.put("procesosEnCola", estCliente.procesosEnCola);
        } else {
            stats.put("ultimoID", "");
            stats.put("procesosEnviados", 0);
            stats.put("procesosCompletados", 0);
            stats.put("procesosEnCola", 0);
        }

        return stats;
    }

    /**
     * Mostrar estado de clientes conectados
     */
    private void mostrarEstadoClientes() {
        System.out.println("\n" + "┌".repeat(70));
        System.out.printf("👥 CLIENTES ACTIVOS: %d%n", clientesConectados.size());
        if (!clientesConectados.isEmpty()) {
            for (String id : clientesConectados) {
                String ip = idClienteToIP.get(id);
                System.out.printf("   • %s [IP: %s]%n", id, ip);
            }
        }
        System.out.println("└".repeat(70));
    }

    /**
     * Mostrar cola de espera actual
     */
    public void mostrarCola() {
        synchronized(lockCola) {
            System.out.println("\n" + "═".repeat(70));
            System.out.println("📋 COLA DE ESPERA FIFO");
            System.out.println("═".repeat(70));

            if (procesoEnEjecucion != null) {
                System.out.printf("🔄 EN EJECUCIÓN: %s (Cliente: %s, CPU: %.2f s)%n",
                        procesoEnEjecucion.getNombreProceso(),
                        procesoEnEjecucion.getIdCliente(),
                        procesoEnEjecucion.getTiempoCPU() / 1000.0);
                System.out.println("─".repeat(70));
            }

            if (colaEspera.isEmpty()) {
                System.out.println("   (Cola vacía)");
            } else {
                System.out.printf("   Procesos en espera: %d%n%n", colaEspera.size());
                int pos = 1;
                for (Proceso p : colaEspera) {
                    System.out.printf("   %d. %s | Cliente: %s | CPU: %.2f s | Esperando: %d s%n",
                            pos++,
                            p.getNombreProceso(),
                            p.getIdCliente(),
                            p.getTiempoCPU() / 1000.0,
                            p.getTiempoTranscurridoSegundos());
                }
            }
            System.out.println("═".repeat(70));
        }
    }

    /**
     * Obtener lista de procesos terminados
     */
    public synchronized List<Proceso> getProcesosTerminados() {
        return new ArrayList<>(procesosTerminados);
    }

    /**
     * Obtener estadísticas por cliente
     */
    public synchronized Map<String, EstadisticasCliente> getEstadisticasPorIP() {
        return new HashMap<>(estadisticasPorIP);
    }

    /**
     * Verificar si la planificación está activa
     */
    public boolean isPlanificacionIniciada() {
        return planificacionIniciada;
    }

    /**
     * Verificar si la planificación está completada
     */
    public boolean isPlanificacionCompletada() {
        return planificacionCompletada;
    }
}