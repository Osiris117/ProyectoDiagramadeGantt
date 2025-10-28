package proyecto_fifo;


import org.apache.xmlrpc.webserver.WebServer;
import org.apache.xmlrpc.server.XmlRpcServer;
import org.apache.xmlrpc.server.PropertyHandlerMapping;
import org.apache.xmlrpc.server.RequestProcessorFactoryFactory;
import org.apache.xmlrpc.server.RequestProcessorFactoryFactory.RequestProcessorFactory;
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
 */
public class ServidorRPC {

    private static final int PUERTO = 8080;
    private static PlanificadorFIFO planificador;

    /**
     * Obtiene todas las direcciones IP disponibles.
     */
    private static List<String> obtenerTodasLasIPs() {
        List<String> ips = new ArrayList<>();

        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();

                if (!iface.isUp()) continue;

                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while(addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();

                    if (addr.getHostAddress().contains(".")) {
                        String ip = addr.getHostAddress();

                        if (addr.isLoopbackAddress()) {
                            ips.add("LOCAL: " + ip);
                        } else if (addr.isSiteLocalAddress()) {
                            ips.add("RED: " + ip);
                        } else {
                            ips.add("PÚBLICA: " + ip);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("⚠️ Error al obtener interfaces de red: " + e.getMessage());
        }

        return ips;
    }

    /**
     * Obtiene la IP principal de red (prioriza WiFi/Ethernet físico).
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
                while(addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();

                    if (addr.getHostAddress().contains(".") && !addr.isLoopbackAddress()) {
                        String ip = addr.getHostAddress();

                        // Priorizar interfaces WiFi/Ethernet físicas
                        if (nombreIface.contains("wlan") || nombreIface.contains("wifi") ||
                                nombreIface.contains("wireless") || nombreIface.contains("en0") ||
                                nombreIface.contains("eth0")) {
                            return ip; // Esta es la mejor opción
                        }

                        // Si no es VirtualBox ni adaptador virtual, guardarla
                        if (!ip.startsWith("192.168.56.") && !ip.startsWith("172.20.")) {
                            mejorIP = ip;
                        } else if (mejorIP.equals("localhost")) {
                            mejorIP = ip; // Al menos tener alguna IP
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("⚠️ Error al obtener IP de red: " + e.getMessage());
        }

        return mejorIP;
    }

    /**
     * Hilo que monitorea y muestra clientes conectados en tiempo real.
     */
    private static class MonitorClientes extends Thread {
        private final PlanificadorFIFO planificador;
        private volatile boolean corriendo = true;
        private int ultimoNumClientes = 0;

        public MonitorClientes(PlanificadorFIFO planificador) {
            this.planificador = planificador;
            setDaemon(true);
        }

        public void detener() {
            corriendo = false;
        }

        @Override
        public void run() {
            try {
                Thread.sleep(2000); // Esperar 2 segundos antes de empezar a monitorear

                while (corriendo) {
                    int numActual = planificador.obtenerNumClientesActivos();

                    if (numActual != ultimoNumClientes) {
                        ultimoNumClientes = numActual;
                    }

                    Thread.sleep(3000); // Revisar cada 3 segundos
                }
            } catch (InterruptedException e) {
                // Hilo interrumpido
            }
        }
    }

    /**
     * Hilo que muestra la cola periódicamente
     */
    private static class MonitorCola extends Thread {
        private final PlanificadorFIFO planificador;
        private volatile boolean corriendo = true;

        public MonitorCola(PlanificadorFIFO planificador) {
            this.planificador = planificador;
            setDaemon(true);
        }

        public void detener() {
            corriendo = false;
        }

        @Override
        public void run() {
            try {
                Thread.sleep(5000); // Esperar 5 segundos antes de empezar

                while (corriendo && planificador.isPlanificacionIniciada()
                        && !planificador.isPlanificacionCompletada()) {
                    Thread.sleep(10000); // Mostrar cada 10 segundos
                    if (corriendo) {
                        planificador.mostrarCola();
                    }
                }
            } catch (InterruptedException e) {
                // Hilo interrumpido
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        MonitorClientes monitorClientes = null;
        MonitorCola monitorCola = null;

        try {
            System.out.println("\n" + "█".repeat(80));
            System.out.println("█" + " ".repeat(78) + "█");
            System.out.println("█        🚀 SERVIDOR RPC - PLANIFICADOR FIFO DE PROCESOS           █");
            System.out.println("█" + " ".repeat(78) + "█");
            System.out.println("█".repeat(80));

            System.out.println("\n⏳ Iniciando servidor en puerto " + PUERTO + "...");

            // Crear instancia del planificador
            planificador = new PlanificadorFIFO();

            // Configurar servidor XML-RPC
            WebServer webServer = new WebServer(PUERTO);
            XmlRpcServer xmlRpcServer = webServer.getXmlRpcServer();

            PropertyHandlerMapping phm = new PropertyHandlerMapping();

            // Configuración de factory para usar la misma instancia (Singleton)
            RequestProcessorFactoryFactory factoryFactory = new RequestProcessorFactoryFactory() {
                @Override
                public RequestProcessorFactory getRequestProcessorFactory(Class pClass) {
                    return new RequestProcessorFactory() {
                        @Override
                        public Object getRequestProcessor(XmlRpcRequest pRequest) {
                            return planificador; // Retornar la instancia directamente
                        }
                    };
                }
            };

            phm.setRequestProcessorFactoryFactory(factoryFactory);
            phm.addHandler("PlanificadorFIFO", PlanificadorFIFO.class);

            xmlRpcServer.setHandlerMapping(phm);

            webServer.start();

            String ipPrincipal = obtenerIpDeRed();
            List<String> todasLasIPs = obtenerTodasLasIPs();

            System.out.println("✅ Servidor iniciado correctamente.\n");

            System.out.println("═".repeat(80));
            System.out.println("              🌐 DIRECCIONES PARA CONECTAR CLIENTES");
            System.out.println("═".repeat(80));

            System.out.println("\n🌐 IPs disponibles:");
            for (String ip : todasLasIPs) {
                String[] partes = ip.split(": ");
                System.out.printf("   [%s] %s%n", partes[0], partes[1]);
            }

            System.out.println("\n💡 Los clientes deben usar:");
            System.out.println("   • Misma PC: 'localhost' o '127.0.0.1'");
            System.out.println("   • Otra PC: '" + ipPrincipal + "'");

            System.out.println("\n" + "═".repeat(80));
            System.out.println("      🟢 SERVIDOR ACTIVO - Esperando conexiones...");
            System.out.println("═".repeat(80));

            // Iniciar monitores
            monitorClientes = new MonitorClientes(planificador);
            monitorClientes.start();

            System.out.println("\n⏸️  Presiona ENTER cuando estés listo para INICIAR la planificación");
            System.out.println("   (Los clientes pueden conectarse antes de iniciar)\n");

            scanner.nextLine();

            // Mostrar clientes conectados y confirmar inicio
            int clientesConectados = planificador.obtenerNumClientesActivos();
            System.out.println("\n" + "═".repeat(80));
            System.out.printf("🎬 INICIANDO PLANIFICACIÓN FIFO con %d cliente(s) conectado(s)%n",
                    clientesConectados);

            if (clientesConectados == 0) {
                System.out.println("⚠️  No hay clientes conectados todavía");
                System.out.println("   Puedes iniciar igual, los clientes podrán conectarse después");
            }

            System.out.println("═".repeat(80) + "\n");

            // Iniciar planificación
            planificador.iniciarPlanificacion();

            // Iniciar monitor de cola
            monitorCola = new MonitorCola(planificador);
            monitorCola.start();

            System.out.println("⏸️  Presiona ENTER para ver el reporte final y detener el servidor");
            System.out.println("   (El sistema seguirá procesando procesos hasta que presiones ENTER)\n");

            scanner.nextLine();

            // Detener monitores
            if (monitorClientes != null) {
                monitorClientes.detener();
            }
            if (monitorCola != null) {
                monitorCola.detener();
            }

            System.out.println("\n🛑 Deteniendo planificador...\n");

            // Detener planificación (procesará procesos pendientes)
            planificador.detenerPlanificacion();

            // Generar reportes finales
            List<Proceso> procesosTerminados = planificador.getProcesosTerminados();
            Map<String, PlanificadorFIFO.EstadisticasCliente> estadisticas =
                    planificador.getEstadisticasPorIP();

            if (!procesosTerminados.isEmpty()) {
                // Generar diagrama de Gantt
                GraficadorGantt.generarGantt(procesosTerminados);

                // Generar gráficos comparativos
                GraficadorGantt.generarGraficoComparativoMetricas(procesosTerminados);
                GraficadorGantt.generarGraficoTiemposPorCliente(estadisticas, procesosTerminados);

                // Generar reporte final con todas las tablas
                GeneradorReportes.generarReporteFinal(procesosTerminados, estadisticas);
            } else {
                System.out.println("\n⚠️  No se procesaron procesos durante esta sesión.\n");
            }

            // Detener servidor
            webServer.shutdown();

            System.out.println("═".repeat(80));
            System.out.println("               ✅ SERVIDOR DETENIDO");
            System.out.println("═".repeat(80) + "\n");

        } catch (Exception e) {
            System.err.println("\n❌ ERROR DEL SERVIDOR: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (monitorClientes != null) {
                monitorClientes.detener();
            }
            if (monitorCola != null) {
                monitorCola.detener();
            }
            scanner.close();
        }
    }
}