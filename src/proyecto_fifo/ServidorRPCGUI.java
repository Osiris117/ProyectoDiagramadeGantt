package proyecto_fifo;

import org.apache.xmlrpc.webserver.WebServer;
import org.apache.xmlrpc.server.XmlRpcServer;
import org.apache.xmlrpc.server.PropertyHandlerMapping;
import org.apache.xmlrpc.server.RequestProcessorFactoryFactory;
import org.apache.xmlrpc.XmlRpcRequest;
import javax.swing.*;
import java.awt.*;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.*;
import java.util.List;

/**
 * Servidor RPC con interfaz gráfica para visualización en tiempo real.
 *
 * CORRECCIONES APLICADAS:
 * - Correcciones para renderizado de botones en macOS (setOpaque y setContentAreaFilled)
 * - Propiedades del sistema para macOS
 * - Corrección del error de genéricos en RequestProcessorFactoryFactory
 */
public class ServidorRPCGUI {
    private static final int PUERTO = 8080;
    private static PlanificadorFIFOGUI planificador;
    private static InterfazServidorGUI interfaz;
    private static WebServer webServer;

    /**
     * Planificador con notificaciones a la interfaz gráfica
     */
    static class PlanificadorFIFOGUI extends PlanificadorFIFO {
        @Override
        public synchronized boolean conectarCliente(String idCliente, String ipCliente) {
            boolean resultado = super.conectarCliente(idCliente, ipCliente);
            if (interfaz != null && resultado) {
                interfaz.notificarClienteConectado(idCliente, ipCliente);
            }
            return resultado;
        }

        @Override
        public synchronized int enviarProceso(String idCliente, String ipCliente,
                                              long tiempoCPU, long tiempoCreacion) {
            int resultado = super.enviarProceso(idCliente, ipCliente, tiempoCPU, tiempoCreacion);
            if (resultado > 0 && interfaz != null) {
                // Buscar el proceso recién agregado
                List<Proceso> terminados = getProcesosTerminados();
                // El proceso aún no está terminado, pero podemos notificar que fue recibido
                // Crear objeto temporal para notificación
                Proceso procesoTemp = new Proceso(
                        "P" + resultado + "_" + idCliente,
                        idCliente,
                        ipCliente,
                        tiempoCPU,
                        tiempoCreacion
                );
                interfaz.notificarProcesoRecibido(procesoTemp);
            }
            return resultado;
        }

        @Override
        public void iniciarPlanificacion() {
            super.iniciarPlanificacion();
            if (interfaz != null) {
                interfaz.agregarLog("🚦 Planificación FIFO iniciada");
            }
        }

        @Override
        public void detenerPlanificacion() {
            super.detenerPlanificacion();
            if (interfaz != null) {
                interfaz.agregarLog("🛑 Planificación detenida - Procesando cola restante");
            }
        }

        // Sobrescribir el método de ejecución para notificar a la GUI
        protected void ejecutarProceso(Proceso proceso) {
            if (interfaz != null) {
                interfaz.notificarProcesoIniciado(proceso.getNombreProceso());
            }

            // Llamar al método original
            super.ejecutarProceso(proceso);

            if (interfaz != null) {
                interfaz.notificarProcesoCompletado(proceso);
            }
        }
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

                while(addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr.getHostAddress().contains(".") && !addr.isLoopbackAddress()) {
                        String ip = addr.getHostAddress();

                        // Priorizar interfaces físicas WiFi/Ethernet
                        if (nombreIface.contains("wlan") || nombreIface.contains("wifi") ||
                                nombreIface.contains("wireless") || nombreIface.contains("en0") ||
                                nombreIface.contains("eth0")) {
                            return ip;
                        }

                        // Evitar adaptadores virtuales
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
     * Inicia el servidor
     */
    private static void iniciarServidor() throws Exception {
        // Crear planificador
        planificador = new PlanificadorFIFOGUI();

        // Configurar servidor XML-RPC
        webServer = new WebServer(PUERTO);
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
    }

    /**
     * Muestra diálogo de bienvenida
     */
    private static void mostrarDialogoBienvenida() {
        String ipPrincipal = obtenerIpDeRed();

        JDialog dialogo = new JDialog((JFrame) null, "🚀 Servidor FIFO", true);
        dialogo.setSize(500, 350);
        dialogo.setLocationRelativeTo(null);
        dialogo.setLayout(new BorderLayout(15, 15));
        dialogo.getContentPane().setBackground(ComponentesGraficos.COLOR_FONDO);

        // Panel principal
        JPanel panelPrincipal = new ComponentesGraficos.PanelRedondeado();
        panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));
        panelPrincipal.setBackground(Color.WHITE);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Título
        JLabel titulo = new JLabel("🚀 Servidor FIFO Iniciado");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(ComponentesGraficos.COLOR_EXITO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("Esperando conexiones de clientes...");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(ComponentesGraficos.COLOR_TEXTO_CLARO);
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelPrincipal.add(titulo);
        panelPrincipal.add(Box.createVerticalStrut(10));
        panelPrincipal.add(subtitulo);
        panelPrincipal.add(Box.createVerticalStrut(30));

        // Información de conexión
        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setOpaque(false);
        panelInfo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel labelPuerto = new JLabel("📡 Puerto: " + PUERTO);
        labelPuerto.setFont(new Font("Segoe UI", Font.BOLD, 14));
        labelPuerto.setForeground(ComponentesGraficos.COLOR_TEXTO);

        JLabel labelIP = new JLabel("🌐 IP del Servidor: " + ipPrincipal);
        labelIP.setFont(new Font("Segoe UI", Font.BOLD, 14));
        labelIP.setForeground(ComponentesGraficos.COLOR_PRIMARIO);

        JLabel labelInstruccion = new JLabel("<html><center>" +
                "Los clientes deben usar esta IP para conectarse<br>" +
                "(o 'localhost' si están en la misma computadora)</center></html>");
        labelInstruccion.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelInstruccion.setForeground(ComponentesGraficos.COLOR_TEXTO_CLARO);
        labelInstruccion.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelInfo.add(labelPuerto);
        panelInfo.add(Box.createVerticalStrut(5));
        panelInfo.add(labelIP);
        panelInfo.add(Box.createVerticalStrut(15));
        panelInfo.add(labelInstruccion);

        panelPrincipal.add(panelInfo);
        panelPrincipal.add(Box.createVerticalStrut(30));

        // Botón continuar
        JButton btnContinuar = new JButton("Continuar →");
        btnContinuar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnContinuar.setForeground(Color.WHITE);
        btnContinuar.setBackground(ComponentesGraficos.COLOR_PRIMARIO);
        btnContinuar.setFocusPainted(false);
        btnContinuar.setBorderPainted(false);
        btnContinuar.setPreferredSize(new Dimension(200, 45));
        btnContinuar.setMaximumSize(new Dimension(200, 45));
        btnContinuar.setAlignmentX(Component.CENTER_ALIGNMENT);

        // *** CORRECCIÓN CRÍTICA PARA MACOS ***
        btnContinuar.setOpaque(true);
        btnContinuar.setContentAreaFilled(true);

        btnContinuar.addActionListener(e -> dialogo.dispose());

        panelPrincipal.add(btnContinuar);

        dialogo.add(panelPrincipal, BorderLayout.CENTER);
        dialogo.setVisible(true);
    }

    public static void main(String[] args) {
        try {
            // *** CONFIGURACIÓN ESPECIAL PARA MACOS ***
            System.setProperty("apple.laf.useScreenMenuBar", "true");
            System.setProperty("com.apple.mrj.application.apple.menu.about.name", "Servidor FIFO");

            // Configurar look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Iniciar servidor en hilo separado
            SwingUtilities.invokeLater(() -> {
                try {
                    // Iniciar servidor RPC
                    iniciarServidor();

                    // Mostrar diálogo de bienvenida
                    mostrarDialogoBienvenida();

                    // Crear interfaz gráfica
                    interfaz = new InterfazServidorGUI(planificador);
                    interfaz.setVisible(true);

                    String ipPrincipal = obtenerIpDeRed();
                    interfaz.agregarLog("✅ Servidor iniciado exitosamente");
                    interfaz.agregarLog("📡 Puerto: " + PUERTO);
                    interfaz.agregarLog("🌐 IP del servidor: " + ipPrincipal);
                    interfaz.agregarLog("⏳ Esperando conexiones de clientes...");

                    // Manejar cierre de ventana
                    interfaz.addWindowListener(new java.awt.event.WindowAdapter() {
                        @Override
                        public void windowClosing(java.awt.event.WindowEvent e) {
                            int opcion = JOptionPane.showConfirmDialog(
                                    interfaz,
                                    "¿Deseas cerrar el servidor?\nSe perderán todas las conexiones activas.",
                                    "Confirmar cierre",
                                    JOptionPane.YES_NO_OPTION,
                                    JOptionPane.WARNING_MESSAGE
                            );

                            if (opcion == JOptionPane.YES_OPTION) {
                                try {
                                    if (planificador.isPlanificacionIniciada() &&
                                            !planificador.isPlanificacionCompletada()) {
                                        planificador.detenerPlanificacion();
                                    }

                                    // Generar reporte final si hay procesos
                                    if (!planificador.getProcesosTerminados().isEmpty()) {
                                        GeneradorReportes.generarReporteFinal(
                                                planificador.getProcesosTerminados(),
                                                planificador.getEstadisticasPorIP()
                                        );
                                    }

                                    webServer.shutdown();
                                    interfaz.agregarLog("🛑 Servidor detenido");
                                } catch (Exception ex) {
                                    ex.printStackTrace();
                                }
                                System.exit(0);
                            }
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "Error al iniciar el servidor:\n" + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
