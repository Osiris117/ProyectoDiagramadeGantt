package proyecto_fifo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.Timer;
import java.awt.*;
import java.util.*;
import java.util.List; // Import explícito para List

// --- CORRECCIÓN 2: Importación estática calificada ---
// Importa *TODOS* los miembros estáticos (colores) Y clases anidadas estáticas (TarjetaInfo, etc.)
import static proyecto_fifo.ComponentesGraficos.*;

/**
 * Interfaz gráfica del servidor con visualización en tiempo real.
 */
public class InterfazServidorGUI extends JFrame {

    private PlanificadorFIFO planificador;

    // Componentes principales
    private TarjetaInfo tarjetaClientes;
    private TarjetaInfo tarjetaProcesos;
    private TarjetaInfo tarjetaCompletados;
    private TarjetaInfo tarjetaEnCola;
    private EtiquetaEstado etiquetaEstado;
    private PanelGantt panelGantt;
    private PanelEstadisticas panelEstadisticasClientes;
    private PanelEstadisticas panelEstadisticasProcesos;
    private JTable tablaCola;
    private DefaultTableModel modeloCola;
    private JTable tablaProcesosTerminados;
    private DefaultTableModel modeloTerminados;
    private JTextArea areaLog;
    private JButton btnIniciar;
    private JButton btnDetener;
    private JButton btnReporte;

    // Colores por cliente
    private Map<String, Color> coloresPorCliente = new HashMap<>();
    private Color[] paletaColores = {
            new Color(37, 99, 235),   // Azul
            new Color(99, 102, 241),  // Índigo
            new Color(139, 92, 246),  // Púrpura
            new Color(236, 72, 153),  // Rosa
            new Color(239, 68, 68),   // Rojo
            new Color(249, 115, 22),  // Naranja
            new Color(234, 179, 8),   // Amarillo
            new Color(34, 197, 94),   // Verde
            new Color(20, 184, 166),  // Turquesa
    };
    private int indiceColorActual = 0;

    // Timer para actualización
    private Timer timerActualizacion;

    public InterfazServidorGUI(PlanificadorFIFO planificador) {
        this.planificador = planificador;

        setTitle("🚀 Servidor FIFO - Visualización en Tiempo Real");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);

        // Configurar apariencia
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        crearInterfaz();
        iniciarActualizacion();
    }

    private void crearInterfaz() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(COLOR_FONDO);

        // Panel superior - Tarjetas de información
        JPanel panelSuperior = crearPanelSuperior();
        add(panelSuperior, BorderLayout.NORTH);

        // Panel central - Pestañas
        JTabbedPane pestanas = crearPestanas();
        add(pestanas, BorderLayout.CENTER);

        // Panel inferior - Log y controles
        JPanel panelInferior = crearPanelInferior();
        add(panelInferior, BorderLayout.SOUTH);
    }

    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Título y estado
        JPanel panelTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        panelTitulo.setBackground(COLOR_FONDO);

        JLabel titulo = new JLabel("🚀 Servidor de Planificación FIFO");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(COLOR_TEXTO);

        etiquetaEstado = new EtiquetaEstado("Esperando inicio", COLOR_ADVERTENCIA);

        panelTitulo.add(titulo);
        panelTitulo.add(Box.createHorizontalStrut(20));
        panelTitulo.add(etiquetaEstado);

        // Tarjetas de información
        JPanel panelTarjetas = new JPanel(new GridLayout(1, 4, 15, 0));
        panelTarjetas.setBackground(COLOR_FONDO);

        tarjetaClientes = new TarjetaInfo("Clientes Activos", "0", COLOR_PRIMARIO);
        tarjetaProcesos = new TarjetaInfo("Procesos Totales", "0", COLOR_SECUNDARIO);
        tarjetaCompletados = new TarjetaInfo("Completados", "0", COLOR_EXITO);
        tarjetaEnCola = new TarjetaInfo("En Cola", "0", COLOR_ADVERTENCIA);

        panelTarjetas.add(tarjetaClientes);
        panelTarjetas.add(tarjetaProcesos);
        panelTarjetas.add(tarjetaCompletados);
        panelTarjetas.add(tarjetaEnCola);

        panel.add(panelTitulo, BorderLayout.NORTH);
        panel.add(panelTarjetas, BorderLayout.CENTER);

        return panel;
    }

    private JTabbedPane crearPestanas() {
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pestanas.setBackground(COLOR_PANEL);

        // Pestaña 1: Diagrama de Gantt
        JPanel panelGanttTab = new JPanel(new BorderLayout());
        panelGanttTab.setBackground(COLOR_PANEL);
        panelGantt = new PanelGantt();
        JScrollPane scrollGantt = new JScrollPane(panelGantt);
        scrollGantt.setBorder(null);
        panelGanttTab.add(scrollGantt, BorderLayout.CENTER);
        pestanas.addTab("📊 Diagrama de Gantt", panelGanttTab);

        // Pestaña 2: Cola de Procesos
        JPanel panelColaTab = crearPanelCola();
        pestanas.addTab("📋 Cola de Procesos", panelColaTab);

        // Pestaña 3: Procesos Completados
        JPanel panelCompletadosTab = crearPanelCompletados();
        pestanas.addTab("✅ Completados", panelCompletadosTab);

        // Pestaña 4: Estadísticas
        JPanel panelEstadisticasTab = crearPanelEstadisticas();
        pestanas.addTab("📈 Estadísticas", panelEstadisticasTab);

        return pestanas;
    }

    private JPanel crearPanelCola() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Título
        JLabel titulo = new JLabel("📋 Procesos en Cola de Espera (FIFO)");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(COLOR_TEXTO);

        // Tabla
        String[] columnas = {"Posición", "Proceso", "Cliente", "Tiempo CPU",
                "Tiempo Esperando", "Estado"};
        modeloCola = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaCola = crearTablaEstilizada(modeloCola);
        JScrollPane scroll = new JScrollPane(tablaCola);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));

        panel.add(titulo, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelCompletados() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Título
        JLabel titulo = new JLabel("✅ Procesos Completados");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(COLOR_TEXTO);

        // Tabla
        String[] columnas = {"Proceso", "Cliente", "T. CPU", "T. Espera",
                "T. Respuesta", "Penalización"};
        modeloTerminados = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaProcesosTerminados = crearTablaEstilizada(modeloTerminados);
        JScrollPane scroll = new JScrollPane(tablaProcesosTerminados);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));

        panel.add(titulo, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelEstadisticas() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 15));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Panel izquierdo - Estadísticas por cliente
        PanelRedondeado panelIzq = new PanelRedondeado(new BorderLayout(10, 10));
        panelIzq.setBackground(Color.WHITE);
        panelIzq.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panelEstadisticasClientes = new PanelEstadisticas(
                "Procesos por Cliente", "Procesos");

        panelIzq.add(panelEstadisticasClientes, BorderLayout.CENTER);

        // Panel derecho - Estadísticas de tiempo
        PanelRedondeado panelDer = new PanelRedondeado(new BorderLayout(10, 10));
        panelDer.setBackground(Color.WHITE);
        panelDer.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panelEstadisticasProcesos = new PanelEstadisticas(
                "Estado de Procesos", "Cantidad");

        panelDer.add(panelEstadisticasProcesos, BorderLayout.CENTER);

        panel.add(panelIzq);
        panel.add(panelDer);

        return panel;
    }

    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        // Panel de log
        JPanel panelLog = new PanelRedondeado(new BorderLayout(5, 5));
        panelLog.setBackground(Color.WHITE);
        panelLog.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelLog.setPreferredSize(new Dimension(0, 150));

        JLabel tituloLog = new JLabel("📜 Registro de Eventos");
        tituloLog.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tituloLog.setForeground(COLOR_TEXTO);

        areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setFont(new Font("Consolas", Font.PLAIN, 11));
        areaLog.setBackground(new Color(249, 250, 251));
        areaLog.setForeground(COLOR_TEXTO);
        JScrollPane scrollLog = new JScrollPane(areaLog);
        scrollLog.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));

        panelLog.add(tituloLog, BorderLayout.NORTH);
        panelLog.add(scrollLog, BorderLayout.CENTER);

        // Panel de controles
        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        panelControles.setBackground(COLOR_FONDO);

        btnIniciar = crearBoton("▶ Iniciar Planificación", COLOR_EXITO);
        btnDetener = crearBoton("⏹ Detener", COLOR_ERROR);
        btnReporte = crearBoton("📊 Generar Reporte", COLOR_PRIMARIO);

        btnDetener.setEnabled(false);
        btnReporte.setEnabled(false);

        btnIniciar.addActionListener(e -> iniciarPlanificacion());
        btnDetener.addActionListener(e -> detenerPlanificacion());
        btnReporte.addActionListener(e -> generarReporte());

        panelControles.add(btnIniciar);
        panelControles.add(btnDetener);
        panelControles.add(btnReporte);

        panel.add(panelLog, BorderLayout.CENTER);
        panel.add(panelControles, BorderLayout.SOUTH);

        return panel;
    }

    private JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setForeground(Color.WHITE);
        boton.setBackground(color);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setPreferredSize(new Dimension(200, 40));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // *** CORRECCIÓN CRÍTICA PARA MACOS ***
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);

        // Efecto hover
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                boton.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                boton.setBackground(color);
            }
        });

        return boton;
    }


    private void iniciarActualizacion() {
        timerActualizacion = new Timer(500, e -> actualizarInterfaz());
        timerActualizacion.start();
    }

    private void actualizarInterfaz() {
        // Actualizar tarjetas
        int numClientes = planificador.obtenerNumClientesActivos();
        List<Proceso> procesosTerminados = planificador.getProcesosTerminados();

        tarjetaClientes.actualizarValor(String.valueOf(numClientes));
        tarjetaCompletados.actualizarValor(String.valueOf(procesosTerminados.size()));

        // Actualizar cola
        actualizarTablaCola();

        // Actualizar procesos terminados
        actualizarTablaCompletados(procesosTerminados);

        // Actualizar estadísticas
        actualizarEstadisticas();
    }

    private void actualizarTablaCola() {
        // Este método sería llamado por el planificador cuando haya cambios
        // Por ahora, se mantiene la tabla vacía hasta que se implemente
        // la sincronización con el planificador
    }

    private void actualizarTablaCompletados(List<Proceso> procesosTerminados) {
        modeloTerminados.setRowCount(0);

        for (Proceso p : procesosTerminados) {
            Object[] fila = {
                    p.getNombreProceso(),
                    p.getIdCliente(),
                    String.format("%.2f s", p.getTiempoCPU() / 1000.0),
                    String.format("%.2f s", p.getTiempoEspera() / 1000.0),
                    String.format("%.2f s", p.getTiempoRespuesta() / 1000.0),
                    String.format("%.2f", p.getPenalizacion())
            };
            modeloTerminados.addRow(fila);
        }
    }

    private void actualizarEstadisticas() {
        Map<String, PlanificadorFIFO.EstadisticasCliente> stats =
                planificador.getEstadisticasPorIP();

        // Estadísticas por cliente
        Map<String, Integer> datosPorCliente = new LinkedHashMap<>();
        for (Map.Entry<String, PlanificadorFIFO.EstadisticasCliente> entry : stats.entrySet()) {
            String id = entry.getValue().ultimoID;
            int completados = entry.getValue().procesosCompletados;
            datosPorCliente.put(id, completados);
        }
        panelEstadisticasClientes.actualizarDatos(datosPorCliente);

        // Estadísticas de procesos
        List<Proceso> terminados = planificador.getProcesosTerminados();
        Map<String, Integer> datosEstado = new LinkedHashMap<>();
        datosEstado.put("Completados", terminados.size());
        datosEstado.put("En Cola", 0); // Actualizar con dato real
        datosEstado.put("En Ejecución", 0); // Actualizar con dato real
        panelEstadisticasProcesos.actualizarDatos(datosEstado);
    }

    private void iniciarPlanificacion() {
        planificador.iniciarPlanificacion();
        etiquetaEstado.actualizarEstado("Planificación activa", COLOR_EXITO);
        btnIniciar.setEnabled(false);
        btnDetener.setEnabled(true);
        agregarLog("🚦 Planificación iniciada");
    }

    private void detenerPlanificacion() {
        planificador.detenerPlanificacion();
        etiquetaEstado.actualizarEstado("Planificación detenida", COLOR_ERROR);
        btnDetener.setEnabled(false);
        btnReporte.setEnabled(true);
        agregarLog("🛑 Planificación detenida");
    }

    private void generarReporte() {
        agregarLog("📊 Generando reporte final...");
        List<Proceso> procesosTerminados = planificador.getProcesosTerminados();
        Map<String, PlanificadorFIFO.EstadisticasCliente> estadisticas =
                planificador.getEstadisticasPorIP();

        // Mostrar ventana de reporte
        VentanaReporte ventanaReporte = new VentanaReporte(procesosTerminados, estadisticas);
        ventanaReporte.setVisible(true);
    }

    public void agregarLog(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = java.time.LocalTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
            areaLog.append(String.format("[%s] %s\n", timestamp, mensaje));
            areaLog.setCaretPosition(areaLog.getDocument().getLength());
        });
    }

    public void notificarClienteConectado(String idCliente, String ip) {
        SwingUtilities.invokeLater(() -> {
            agregarLog("👤 Cliente conectado: " + idCliente + " [" + ip + "]");

            // Asignar color al cliente
            if (!coloresPorCliente.containsKey(ip)) {
                coloresPorCliente.put(ip, paletaColores[indiceColorActual % paletaColores.length]);
                indiceColorActual++;
            }
        });
    }

    public void notificarProcesoRecibido(Proceso proceso) {
        SwingUtilities.invokeLater(() -> {
            agregarLog("📥 Proceso recibido: " + proceso.getNombreProceso() +
                    " de " + proceso.getIdCliente());

            // Agregar al Gantt
            Color colorCliente = coloresPorCliente.getOrDefault(
                    proceso.getIpCliente(), COLOR_PRIMARIO);
            panelGantt.agregarProceso(proceso.getNombreProceso(),
                    proceso.getIdCliente(), colorCliente);

            // Actualizar contador
            int total = Integer.parseInt(tarjetaProcesos.toString().replaceAll("\\D", ""));
            tarjetaProcesos.actualizarValor(String.valueOf(total + 1));
        });
    }

    public void notificarProcesoIniciado(String nombreProceso) {
        SwingUtilities.invokeLater(() -> {
            agregarLog("▶️ Ejecutando: " + nombreProceso);
            panelGantt.iniciarProceso(nombreProceso);
        });
    }

    public void notificarProcesoCompletado(Proceso proceso) {
        SwingUtilities.invokeLater(() -> {
            agregarLog("✅ Completado: " + proceso.getNombreProceso() +
                    String.format(" (P: %.2f)", proceso.getPenalizacion()));
            panelGantt.finalizarProceso(proceso.getNombreProceso());
        });
    }

    /**
     * Ventana de reporte final
     */
    class VentanaReporte extends JDialog {
        public VentanaReporte(List<Proceso> procesos,
                              Map<String, PlanificadorFIFO.EstadisticasCliente> stats) {
            super(InterfazServidorGUI.this, "📊 Reporte Final", true);
            setSize(900, 700);
            setLocationRelativeTo(InterfazServidorGUI.this);

            JTextArea areaReporte = new JTextArea();
            areaReporte.setEditable(false);
            areaReporte.setFont(new Font("Consolas", Font.PLAIN, 12));
            areaReporte.setMargin(new Insets(15, 15, 15, 15));

            // Generar texto del reporte
            StringBuilder reporte = new StringBuilder();
            reporte.append("═══════════════════════════════════════════════════\n");
            reporte.append("          📊 REPORTE FINAL DEL SERVIDOR\n");
            reporte.append("═══════════════════════════════════════════════════\n\n");

            reporte.append("Procesos completados: ").append(procesos.size()).append("\n");
            reporte.append("Clientes participantes: ").append(stats.size()).append("\n\n");

            if (!procesos.isEmpty()) {
                double tiempoEsperaPromedio = procesos.stream()
                        .mapToDouble(p -> p.getTiempoEspera() / 1000.0)
                        .average()
                        .orElse(0.0);

                double penalizacionPromedio = procesos.stream()
                        .mapToDouble(Proceso::getPenalizacion)
                        .average()
                        .orElse(0.0);

                reporte.append("Tiempo de espera promedio: ")
                        .append(String.format("%.2f segundos\n", tiempoEsperaPromedio));
                reporte.append("Penalización promedio: ")
                        .append(String.format("%.2f\n\n", penalizacionPromedio));
            }

            reporte.append("═══════════════════════════════════════════════════\n");
            reporte.append("Para ver el reporte completo con todas las tablas,\n");
            reporte.append("revisa la consola del servidor.\n");
            reporte.append("═══════════════════════════════════════════════════\n");

            areaReporte.setText(reporte.toString());

            JScrollPane scroll = new JScrollPane(areaReporte);
            add(scroll, BorderLayout.CENTER);

            JButton btnCerrar = new JButton("Cerrar");
            btnCerrar.addActionListener(e -> dispose());

            JPanel panelBotones = new JPanel();
            panelBotones.add(btnCerrar);
            add(panelBotones, BorderLayout.SOUTH);
        }
    }
}