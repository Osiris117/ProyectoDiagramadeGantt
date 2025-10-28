package proyecto_fifo;

import org.apache.xmlrpc.webserver.WebServer;
import org.apache.xmlrpc.server.XmlRpcServer;
import org.apache.xmlrpc.server.PropertyHandlerMapping;
import org.apache.xmlrpc.server.RequestProcessorFactoryFactory;
import org.apache.xmlrpc.XmlRpcRequest;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Map;

/**
 * Servidor RPC para planificación FIFO de procesos distribuidos.
 * Gestiona conexiones de múltiples clientes y ejecuta procesos en orden FIFO.
 *
 * CORRECCIONES APLICADAS:
 * - Corrección del error de genéricos en RequestProcessorFactoryFactory
 * - Uso correcto de getEstadisticasPorIP() que retorna Map<String, EstadisticasCliente>
 * - Eliminados métodos que no existen en GeneradorReportes
 */
public class ServidorRPC {
    private static final int PUERTO = 8080;
    private static PlanificadorFIFO planificador;

    /**
     * Obtiene todas las direcciones IP disponibles
     */
    private static List<String> obtenerTodasLasIPs() {
        List<String> ips = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (iface.isLoopback() || !iface.isUp())
                    continue;

                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    String ip = addr.getHostAddress();

                    // Solo IPs IPv4
                    if (ip.contains(".") && !addr.isLoopbackAddress()) {
                        // Clasificar tipo de IP
                        String tipo;
                        if (addr.isSiteLocalAddress()) {
                            tipo = "RED";
                        } else if (addr.isLoopbackAddress()) {
                            tipo = "LOCAL";
                        } else {
                            tipo = "PÚBLICA";
                        }

                        ips.add(String.format("%-15s [%s - %s]", ip, tipo, iface.getName()));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error al obtener IPs: " + e.getMessage());
        }
        return ips;
    }

    /**
     * Obtiene la IP principal de red
     */
    private static String obtenerIpDeRed() {
        String mejorIP = "localhost";
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (iface.isLoopback() || !iface.isUp())
                    continue;

                String nombreIface = iface.getName().toLowerCase();
                Enumeration<InetAddress> addresses = iface.getInetAddresses();

                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr.getHostAddress().contains(".") && !addr.isLoopbackAddress()) {
                        String ip = addr.getHostAddress();

                        // Priorizar interfaces físicas WiFi/Ethernet
                        if (nombreIface.contains("wlan") || nombreIface.contains("wifi") ||
                                nombreIface.contains("wireless") || nombreIface.contains("en0") ||
                                nombreIface.contains("eth0")) {
                            return ip;
                        }

                        // Evitar adaptadores virtuales de VirtualBox (192.168.56.x)
                        // y adaptadores compartidos (172.20.x)
                        if (!ip.startsWith("192.168.56.") && !ip.startsWith("172.20.")) {
                            mejorIP = ip;
                        } else if (mejorIP.equals("localhost")) {
                            mejorIP = ip;
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error al obtener IP: " + e.getMessage());
        }
        return mejorIP;
    }

    /**
     * Monitor de clientes conectados (hilo)
     */
    static class MonitorClientes extends Thread {
        private volatile boolean corriendo = true;

        @Override
        public void run() {
            int clientesAnteriores = 0;

            try {
                Thread.sleep(2000); // Esperar antes de iniciar
            } catch (InterruptedException e) {
                return;
            }

            while (corriendo) {
                try {
                    int clientesActuales = planificador.obtenerNumClientesActivos();

                    if (clientesActuales != clientesAnteriores) {
                        System.out.printf("\r🔔 Clientes conectados: %d    ", clientesActuales);
                        System.out.flush();
                        clientesAnteriores = clientesActuales;
                    }

                    Thread.sleep(3000); // Revisar cada 3 segundos
                } catch (InterruptedException e) {
                    break;
                }
            }
        }

        public void detener() {
            corriendo = false;
        }
    }

    /**
     * Monitor de la cola (hilo)
     */
    static class MonitorCola extends Thread {
        private volatile boolean corriendo = true;

        @Override
        public void run() {
            try {
                Thread.sleep(5000); // Esperar antes de iniciar
            } catch (InterruptedException e) {
                return;
            }

            while (corriendo) {
                try {
                    if (planificador.isPlanificacionIniciada() &&
                            !planificador.isPlanificacionCompletada()) {
                        planificador.mostrarCola();
                    }

                    Thread.sleep(10000); // Mostrar cola cada 10 segundos
                } catch (InterruptedException e) {
                    break;
                }
            }
        }

        public void detener() {
            corriendo = false;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("\n" + "═".repeat(80));
        System.out.println("  🖥️  SERVIDOR RPC - PLANIFICADOR FIFO");
        System.out.println("═".repeat(80));

        try {
            // ===== FASE 1: Inicializar servidor =====
            System.out.println("\n📡 Iniciando servidor XML-RPC...");

            planificador = new PlanificadorFIFO();

            // Configurar servidor XML-RPC
            WebServer webServer = new WebServer(PUERTO);
            XmlRpcServer xmlRpcServer = webServer.getXmlRpcServer();
            PropertyHandlerMapping phm = new PropertyHandlerMapping();

            // *** CORRECCIÓN DEL ERROR DE GENÉRICOS ***
            // Patrón Singleton: garantiza que todos los clientes usan la misma instancia
            RequestProcessorFactoryFactory factoryFactory = new RequestProcessorFactoryFactory() {
                @Override
                @SuppressWarnings("rawtypes")
                public RequestProcessorFactoryFactory.RequestProcessorFactory getRequestProcessorFactory(Class pClass) {
                    return new RequestProcessorFactoryFactory.RequestProcessorFactory() {
                        @Override
                        public Object getRequestProcessor(XmlRpcRequest pRequest) {
                            return planificador;
                        }
                    };
                }
            };

            phm.setRequestProcessorFactoryFactory(factoryFactory);
            phm.addHandler("PlanificadorFIFO", PlanificadorFIFO.class);
            xmlRpcServer.setHandlerMapping(phm);

            webServer.start();

            System.out.println("✅ Servidor iniciado exitosamente en puerto " + PUERTO);

            // ===== FASE 2: Información de conexión =====
            System.out.println("\n" + "─".repeat(80));
            System.out.println("📍 DIRECCIONES IP DISPONIBLES:");
            System.out.println("─".repeat(80));

            List<String> ips = obtenerTodasLasIPs();
            if (ips.isEmpty()) {
                System.out.println("   • localhost (127.0.0.1) [LOCAL]");
            } else {
                System.out.println("   • localhost (127.0.0.1) [LOCAL]");
                for (String ip : ips) {
                    System.out.println("   • " + ip);
                }
            }

            String ipPrincipal = obtenerIpDeRed();
            System.out.println("\n💡 IP RECOMENDADA PARA CLIENTES:");
            System.out.println("   • Mismo PC: localhost o 127.0.0.1");
            System.out.println("   • Otra PC: " + ipPrincipal);

            System.out.println("\n" + "─".repeat(80));

            // Iniciar monitor de clientes
            MonitorClientes monitorClientes = new MonitorClientes();
            monitorClientes.setDaemon(true);
            monitorClientes.start();

            // ===== FASE 3: Esperar clientes =====
            System.out.println("\n⏳ Esperando clientes...");
            System.out.println("   Presiona ENTER cuando quieras INICIAR la planificación");
            scanner.nextLine();

            System.out.println("\n🔔 Clientes conectados: " +
                    planificador.obtenerNumClientesActivos());

            // ===== FASE 4: Iniciar planificación =====
            System.out.println("\n" + "═".repeat(80));
            System.out.println("🚀 INICIANDO PLANIFICACIÓN FIFO");
            System.out.println("═".repeat(80));

            planificador.iniciarPlanificacion();

            // Iniciar monitor de cola
            MonitorCola monitorCola = new MonitorCola();
            monitorCola.setDaemon(true);
            monitorCola.start();

            System.out.println("\n   Presiona ENTER cuando quieras DETENER y generar reportes");
            scanner.nextLine();

            // ===== FASE 5: Detener y generar reportes =====
            System.out.println("\n🛑 Deteniendo planificación...");

            // Detener monitores
            monitorClientes.detener();
            monitorCola.detener();

            // Detener planificación (procesa cola restante)
            planificador.detenerPlanificacion();

            // Obtener resultados
            List<Proceso> procesosTerminados = planificador.getProcesosTerminados();
            Map<String, PlanificadorFIFO.EstadisticasCliente> estadisticasPorIP =
                    planificador.getEstadisticasPorIP();

            if (!procesosTerminados.isEmpty()) {
                System.out.println("\n📊 Generando reportes...\n");

                // Generar diagrama de Gantt
                GraficadorGantt.generarGantt(procesosTerminados);

                // Generar reporte final completo
                GeneradorReportes.generarReporteFinal(procesosTerminados, estadisticasPorIP);
            } else {
                System.out.println("\n⚠️  No se ejecutaron procesos.");
            }

            // Apagar servidor
            webServer.shutdown();
            System.out.println("\n✅ Servidor detenido correctamente");

        } catch (Exception e) {
            System.err.println("\n❌ Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }

        System.out.println("\n" + "═".repeat(80));
        System.out.println("  👋 Gracias por usar el Servidor FIFO");
        System.out.println("═".repeat(80) + "\n");
    }
}
