package proyecto_fifo;

import org.apache.xmlrpc.client.XmlRpcClient;
import org.apache.xmlrpc.client.XmlRpcClientConfigImpl;
import org.apache.xmlrpc.XmlRpcException;
import java.net.URL;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Cliente RPC que envía procesos al planificador FIFO.
 * Permite enviar múltiples procesos y muestra resumen de resultados.
 *
 * CORRECCIONES APLICADAS:
 * - Timeouts aumentados a 30s/60s para mayor estabilidad
 * - Mejoras en el manejo de errores
 * - Configuraciones adicionales para estabilidad de conexión
 */
public class ClienteRPC implements Runnable {
    private final String idCliente;
    private final String ipCliente;
    private final XmlRpcClient client;
    private final String serverUrl;
    private final int numProcesos;
    private final List<ConfiguracionProceso> procesosAEnviar;

    // Estadísticas previas (de sesiones anteriores)
    private int procesosEnviadosPrevios = 0;
    private int procesosCompletadosPrevios = 0;
    private int sesionesAnteriores = 0;

    // *** TIMEOUTS AUMENTADOS PARA MEJOR ESTABILIDAD ***
    private static final int CONNECTION_TIMEOUT = 30000;  // 30 segundos (antes: 5s)
    private static final int REPLY_TIMEOUT = 60000;       // 60 segundos (antes: 15s)

    /**
     * Clase interna para configurar procesos antes de enviarlos
     */
    private static class ConfiguracionProceso {
        long tiempoCPU;
        long tiempoCreacion;

        ConfiguracionProceso(long tiempoCPU, long tiempoCreacion) {
            this.tiempoCPU = tiempoCPU;
            this.tiempoCreacion = tiempoCreacion;
        }
    }

    public ClienteRPC(String idCliente, String serverUrl, int numProcesos,
                      List<ConfiguracionProceso> procesosAEnviar) throws Exception {
        this.idCliente = idCliente;
        this.serverUrl = serverUrl;
        this.numProcesos = numProcesos;
        this.procesosAEnviar = procesosAEnviar;

        // Obtener la IP local del cliente
        this.ipCliente = obtenerIPLocal();

        // Configurar cliente RPC con timeouts aumentados
        XmlRpcClientConfigImpl config = new XmlRpcClientConfigImpl();
        config.setServerURL(new URL(serverUrl));
        config.setConnectionTimeout(CONNECTION_TIMEOUT);
        config.setReplyTimeout(REPLY_TIMEOUT);

        // *** CONFIGURACIONES ADICIONALES PARA ESTABILIDAD ***
        config.setEnabledForExtensions(true);
        config.setContentLengthOptional(false);

        client = new XmlRpcClient();
        client.setConfig(config);

        System.out.println("✓ Cliente configurado con timeouts: " +
                "conexión=" + (CONNECTION_TIMEOUT/1000) + "s, " +
                "respuesta=" + (REPLY_TIMEOUT/1000) + "s");
    }

    /**
     * Obtiene la dirección IP local del cliente
     */
    private String obtenerIPLocal() {
        try {
            InetAddress ip = InetAddress.getLocalHost();
            return ip.getHostAddress();
        } catch (Exception e) {
            return "unknown";
        }
    }

    /**
     * Recupera estadísticas previas de sesiones anteriores desde esta IP
     */
    private void recuperarEstadisticasPrevias() {
        try {
            Object[] params = new Object[]{ipCliente};
            Object resultado = client.execute("PlanificadorFIFO.obtenerEstadisticasCliente", params);

            if (resultado != null && resultado instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> stats = (Map<String, Object>) resultado;

                String ultimoID = (String) stats.get("ultimoID");
                Integer enviadosPrevios = (Integer) stats.get("procesosEnviados");
                Integer completadosPrevios = (Integer) stats.get("procesosCompletados");

                if (enviadosPrevios != null && enviadosPrevios > 0) {
                    procesosEnviadosPrevios = enviadosPrevios;
                    procesosCompletadosPrevios = (completadosPrevios != null) ? completadosPrevios : 0;

                    System.out.println("\n" + "═".repeat(70));
                    System.out.println("📊 ESTADÍSTICAS PREVIAS DETECTADAS");
                    System.out.println("═".repeat(70));
                    System.out.printf("🔄 Esta IP ya participó antes (ID anterior: %s)%n", ultimoID);
                    System.out.printf("📤 Procesos enviados previos: %d%n", procesosEnviadosPrevios);
                    System.out.printf("✅ Procesos completados previos: %d%n", procesosCompletadosPrevios);
                    System.out.println("═".repeat(70));
                    System.out.println("ℹ️ Tu resumen final incluirá estas estadísticas acumuladas\n");
                } else {
                    System.out.println("ℹ️ Primera conexión desde esta IP\n");
                }
            } else {
                System.out.println("ℹ️ Primera conexión desde esta IP\n");
            }
        } catch (Exception e) {
            System.out.println("ℹ️ Primera conexión desde esta IP\n");
        }
    }

    /**
     * Conectar al servidor
     */
    private boolean conectarAlServidor() {
        try {
            System.out.printf("🔌 Conectando al servidor %s...%n", serverUrl);
            System.out.printf("🌐 Tu IP: %s%n", ipCliente);

            Object[] params = new Object[]{idCliente, ipCliente};
            Boolean exito = (Boolean) client.execute("PlanificadorFIFO.conectarCliente", params);

            if (exito != null && exito) {
                System.out.printf("✅ Conectado exitosamente como Cliente %s%n", idCliente);

                // Recuperar estadísticas previas
                recuperarEstadisticasPrevias();

                System.out.println("⏳ Esperando que el servidor inicie la planificación...\n");
                return true;
            }
        } catch (Exception e) {
            System.err.printf("❌ Error al conectar: %s%n", e.getMessage());
            System.err.println("\n💡 Verifica que:");
            System.err.println("   • El servidor esté corriendo");
            System.err.println("   • La IP sea correcta");
            System.err.println("   • El firewall permita el puerto 8080\n");
        }
        return false;
    }

    /**
     * Desconectar del servidor
     */
    private void desconectarDelServidor() {
        try {
            Object[] params = new Object[]{idCliente};
            client.execute("PlanificadorFIFO.desconectarCliente", params);
        } catch (Exception e) {
            // Ignorar errores en desconexión
        }
    }

    /**
     * Enviar un proceso al servidor
     */
    private int enviarProceso(ConfiguracionProceso config, int numeroProceso) {
        try {
            Object[] params = new Object[]{
                    idCliente,
                    ipCliente,
                    config.tiempoCPU,
                    config.tiempoCreacion
            };

            Integer resultado = (Integer) client.execute("PlanificadorFIFO.enviarProceso", params);

            if (resultado == null) {
                System.err.println("❌ Error: respuesta nula del servidor");
                return -999;
            } else if (resultado == -1) {
                return -1; // Planificación no iniciada
            } else if (resultado == -2) {
                return -2; // Planificación completada
            } else {
                // Posición en cola
                return resultado;
            }

        } catch (XmlRpcException e) {
            System.err.printf("⚠️ Timeout o error en envío del proceso %d%n", numeroProceso);
            return -999;
        } catch (Exception e) {
            System.err.println("❌ Error al enviar proceso: " + e.getMessage());
            return -999;
        }
    }

    @Override
    public void run() {
        if (!conectarAlServidor()) {
            return;
        }

        System.out.println("═".repeat(70));
        System.out.printf("📤 PREPARANDO ENVÍO DE %d PROCESO(S)%n", numProcesos);
        System.out.println("═".repeat(70));

        List<ProcesoEnviado> procesosEnviados = new ArrayList<>();
        int procesosEnCola = 0;
        boolean planificacionIniciada = false;

        // Esperar a que la planificación inicie
        System.out.println("\n⏳ Esperando que el servidor inicie la planificación...");

        while (!planificacionIniciada) {
            try {
                Thread.sleep(1000);

                // Intentar enviar el primer proceso para verificar si ya inició
                ConfiguracionProceso primerProceso = procesosAEnviar.get(0);
                int resultado = enviarProceso(primerProceso, 1);

                if (resultado >= 0) {
                    // ¡Planificación iniciada!
                    planificacionIniciada = true;
                    procesosEnviados.add(new ProcesoEnviado(1, primerProceso, resultado));
                    procesosEnCola++;

                    System.out.println("\n🚦 La planificación ha iniciado. Enviando procesos...\n");
                    System.out.println("┌" + "─".repeat(68) + "┐");
                    System.out.printf("│ ✅ Proceso 1/%d enviado - Posición en cola: %d%n",
                            numProcesos, resultado);
                    System.out.printf("│    Tiempo CPU: %.2f s%n", primerProceso.tiempoCPU / 1000.0);
                    System.out.println("└" + "─".repeat(68) + "┘");
                } else if (resultado == -2) {
                    System.err.println("⚠️ La planificación ya fue completada por el servidor.");
                    desconectarDelServidor();
                    return;
                }

            } catch (InterruptedException e) {
                break;
            }
        }

        // Enviar los procesos restantes
        for (int i = 1; i < procesosAEnviar.size(); i++) {
            ConfiguracionProceso config = procesosAEnviar.get(i);
            int numeroProceso = i + 1;

            // Delay aleatorio entre envíos
            try {
                long delay = ThreadLocalRandom.current().nextLong(100, 500);
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                break;
            }

            int posicion = enviarProceso(config, numeroProceso);

            if (posicion >= 0) {
                procesosEnviados.add(new ProcesoEnviado(numeroProceso, config, posicion));
                procesosEnCola++;

                System.out.println("┌" + "─".repeat(68) + "┐");
                System.out.printf("│ ✅ Proceso %d/%d enviado - Posición en cola: %d%n",
                        numeroProceso, numProcesos, posicion);
                System.out.printf("│    Tiempo CPU: %.2f s%n", config.tiempoCPU / 1000.0);
                System.out.println("└" + "─".repeat(68) + "┘");
            } else if (posicion == -2) {
                System.err.println("⚠️ Planificación completada. No se pueden enviar más procesos.");
                break;
            } else {
                System.err.printf("❌ No se pudo enviar el proceso %d%n", numeroProceso);
            }
        }

        desconectarDelServidor();

        // Mostrar resumen de la sesión
        mostrarResumenSesion(procesosEnviados);
    }

    /**
     * Muestra el resumen de la sesión actual
     */
    private void mostrarResumenSesion(List<ProcesoEnviado> procesosEnviados) {
        System.out.println("\n" + "═".repeat(70));
        System.out.println("  📊 RESUMEN DE ESTA SESIÓN");
        System.out.println("═".repeat(70));

        int procesosEnviadosActuales = procesosEnviados.size();
        System.out.printf("✅ Procesos enviados al servidor: %d/%d%n",
                procesosEnviadosActuales, numProcesos);

        if (!procesosEnviados.isEmpty()) {
            System.out.println("\n📋 LISTA DE PROCESOS ENVIADOS:");
            System.out.println(String.format("%-15s %-20s %-20s",
                    "Proceso", "Tiempo CPU", "Posición Cola"));
            System.out.println("─".repeat(70));

            for (ProcesoEnviado p : procesosEnviados) {
                System.out.println(String.format("%-15s %-20s %-20d",
                        "Proceso #" + p.numero,
                        String.format("%.2f s", p.config.tiempoCPU / 1000.0),
                        p.posicionCola));
            }

            double tiempoCPUTotal = procesosEnviados.stream()
                    .mapToDouble(p -> p.config.tiempoCPU / 1000.0)
                    .sum();
            double tiempoCPUPromedio = tiempoCPUTotal / procesosEnviados.size();

            System.out.println("─".repeat(70));
            System.out.printf("⏱️  Tiempo CPU total solicitado: %.2f segundos%n", tiempoCPUTotal);
            System.out.printf("⏱️  Tiempo CPU promedio: %.2f segundos%n", tiempoCPUPromedio);
        }

        System.out.println("═".repeat(70));

        // Mostrar estadísticas acumuladas si existen
        if (procesosEnviadosPrevios > 0 || sesionesAnteriores > 0) {
            int totalEnviados = procesosEnviadosPrevios + procesosEnviadosActuales;

            System.out.println("\n" + "═".repeat(70));
            System.out.println("  📊 TOTAL ACUMULADO (TODAS LAS SESIONES)");
            System.out.println("═".repeat(70));
            System.out.printf("📤 Total de procesos enviados: %d%n", totalEnviados);
            System.out.println("═".repeat(70));
        }

        System.out.println();
    }

    /**
     * Clase interna para almacenar información de procesos enviados
     */
    private static class ProcesoEnviado {
        int numero;
        ConfiguracionProceso config;
        int posicionCola;

        ProcesoEnviado(int numero, ConfiguracionProceso config, int posicionCola) {
            this.numero = numero;
            this.config = config;
            this.posicionCola = posicionCola;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("\n" + "═".repeat(70));
        System.out.println("  🖥️  CLIENTE RPC - PLANIFICADOR FIFO");
        System.out.println("═".repeat(70));

        // Solicitar IP del servidor
        System.out.print("\n🔗 IP del Servidor (localhost o IP): ");
        String host = scanner.nextLine().trim();
        if (host.isEmpty()) {
            host = "localhost";
            System.out.println("   → Usando 'localhost'");
        }

        // Solicitar ID del cliente
        String id = "";
        while (id.isEmpty()) {
            System.out.print("🆔 Tu identificador de cliente (ej: C1, C2, C3): ");
            id = scanner.nextLine().trim();
            if (id.isEmpty()) {
                System.out.println("   ⚠️  El ID no puede estar vacío. Por favor ingresa un identificador.");
            }
        }

        // Solicitar número de procesos
        int numProcesos = 0;
        while (numProcesos <= 0) {
            System.out.print("📊 ¿Cuántos procesos quieres enviar? (1-50): ");
            try {
                numProcesos = Integer.parseInt(scanner.nextLine().trim());
                if (numProcesos <= 0 || numProcesos > 50) {
                    System.out.println("   ⚠️  Por favor ingresa un número entre 1 y 50.");
                    numProcesos = 0;
                }
            } catch (NumberFormatException e) {
                System.out.println("   ⚠️  Por favor ingresa un número válido.");
            }
        }

        // Solicitar modo de configuración
        System.out.println("\n⚙️  CONFIGURACIÓN DE PROCESOS:");
        System.out.println("   1. Automático (tiempos aleatorios)");
        System.out.println("   2. Manual (ingresar cada tiempo)");
        System.out.print("➤ Selecciona modo (1 o 2): ");
        String modo = scanner.nextLine().trim();

        List<ConfiguracionProceso> procesosAEnviar = new ArrayList<>();

        if (modo.equals("2")) {
            // Modo manual
            System.out.println("\n📝 Ingresa los tiempos para cada proceso:");
            for (int i = 1; i <= numProcesos; i++) {
                System.out.printf("\n--- Proceso %d/%d ---%n", i, numProcesos);

                double tiempoCPU = 0;
                while (tiempoCPU <= 0) {
                    System.out.print("   Tiempo de CPU (segundos, ej: 2.5): ");
                    try {
                        tiempoCPU = Double.parseDouble(scanner.nextLine().trim());
                        if (tiempoCPU <= 0) {
                            System.out.println("   ⚠️  El tiempo debe ser mayor a 0.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("   ⚠️  Por favor ingresa un número válido.");
                    }
                }

                long tiempoCPUMs = (long) (tiempoCPU * 1000);
                long tiempoCreacion = 100; // Fijo por simplicidad
                procesosAEnviar.add(new ConfiguracionProceso(tiempoCPUMs, tiempoCreacion));
            }
        } else {
            // Modo automático
            System.out.println("\n🎲 Generando tiempos aleatorios para los procesos...");
            for (int i = 0; i < numProcesos; i++) {
                // Tiempos CPU entre 1 y 5 segundos
                long tiempoCPU = ThreadLocalRandom.current().nextLong(1000, 5000);
                long tiempoCreacion = 100;
                procesosAEnviar.add(new ConfiguracionProceso(tiempoCPU, tiempoCreacion));
            }
            System.out.println("✅ Tiempos generados automáticamente.");
        }

        String url = "http://" + host + ":8080/";

        System.out.println("\n" + "═".repeat(70));
        System.out.println("🚀 Iniciando cliente...");
        System.out.println("═".repeat(70) + "\n");

        try {
            ClienteRPC cliente = new ClienteRPC(id, url, numProcesos, procesosAEnviar);
            cliente.run();
        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}
