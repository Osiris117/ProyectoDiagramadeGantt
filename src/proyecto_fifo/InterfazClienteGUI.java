package proyecto_fifo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.Timer;
import java.awt.*;
import java.util.*;
import java.util.List; // Import explícito para List

// --- CORRECCIÓN 2: Importación estática calificada ---
import static proyecto_fifo.ComponentesGraficos.*;

/**
 * Interfaz gráfica del cliente con visualización de envío de procesos.
 */
public class InterfazClienteGUI extends JFrame {

    private String idCliente;
    private String ipServidor;
    private int numProcesos;

    // Componentes
    private TarjetaInfo tarjetaEnviados;
    private TarjetaInfo tarjetaAceptados;
    private TarjetaInfo tarjetaRechazados;
    private TarjetaInfo tarjetaTiempoCPU;
    private EtiquetaEstado etiquetaEstado;
    private JTable tablaProcesos;
    private DefaultTableModel modeloProcesos;
    private JTextArea areaLog;
    private JProgressBar barraProgreso;
    private PanelEstadisticas panelEstadisticasTiempos;

    // Estadísticas
    private int procesosEnviados = 0;
    private int procesosAceptados = 0;
    private int procesosRechazados = 0;
    private double tiempoCPUTotal = 0;

    public InterfazClienteGUI(String idCliente, String ipServidor, int numProcesos) {
        this.idCliente = idCliente;
        this.ipServidor = ipServidor;
        this.numProcesos = numProcesos;

        setTitle("🖥️ Cliente FIFO: " + idCliente);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        // Configurar apariencia
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        crearInterfaz();
    }

    private void crearInterfaz() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(COLOR_FONDO);

        // Panel superior
        JPanel panelSuperior = crearPanelSuperior();
        add(panelSuperior, BorderLayout.NORTH);

        // Panel central
        JTabbedPane pestanas = crearPestanas();
        add(pestanas, BorderLayout.CENTER);

        // Panel inferior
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

        JLabel titulo = new JLabel("🖥️ Cliente: " + idCliente);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(COLOR_TEXTO);

        JLabel labelServidor = new JLabel("→ Servidor: " + ipServidor);
        labelServidor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        labelServidor.setForeground(COLOR_TEXTO_CLARO);

        etiquetaEstado = new EtiquetaEstado("Conectando...", COLOR_ADVERTENCIA);

        panelTitulo.add(titulo);
        panelTitulo.add(Box.createHorizontalStrut(10));
        panelTitulo.add(labelServidor);
        panelTitulo.add(Box.createHorizontalStrut(20));
        panelTitulo.add(etiquetaEstado);

        // Tarjetas
        JPanel panelTarjetas = new JPanel(new GridLayout(1, 4, 15, 0));
        panelTarjetas.setBackground(COLOR_FONDO);

        tarjetaEnviados = new TarjetaInfo("Procesos Enviados", "0", COLOR_PRIMARIO);
        tarjetaAceptados = new TarjetaInfo("Aceptados", "0", COLOR_EXITO);
        tarjetaRechazados = new TarjetaInfo("Rechazados", "0", COLOR_ERROR);
        tarjetaTiempoCPU = new TarjetaInfo("Tiempo CPU Total", "0.0s", COLOR_SECUNDARIO);

        tarjetaEnviados.actualizarSubtitulo("de " + numProcesos);

        panelTarjetas.add(tarjetaEnviados);
        panelTarjetas.add(tarjetaAceptados);
        panelTarjetas.add(tarjetaRechazados);
        panelTarjetas.add(tarjetaTiempoCPU);

        panel.add(panelTitulo, BorderLayout.NORTH);
        panel.add(panelTarjetas, BorderLayout.CENTER);

        return panel;
    }

    private JTabbedPane crearPestanas() {
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pestanas.setBackground(COLOR_PANEL);

        // Pestaña 1: Procesos
        JPanel panelProcesos = crearPanelProcesos();
        pestanas.addTab("📋 Mis Procesos", panelProcesos);

        // Pestaña 2: Estadísticas
        JPanel panelEstadisticas = crearPanelEstadisticas();
        pestanas.addTab("📊 Estadísticas", panelEstadisticas);

        return pestanas;
    }

    private JPanel crearPanelProcesos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Título
        JLabel titulo = new JLabel("📋 Estado de Procesos Enviados");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(COLOR_TEXTO);

        // Tabla
        String[] columnas = {"#", "Proceso", "Tiempo CPU", "Estado", "Posición Cola", "Hora Envío"};
        modeloProcesos = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaProcesos = crearTablaEstilizada(modeloProcesos);
        JScrollPane scroll = new JScrollPane(tablaProcesos);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240), 1));

        panel.add(titulo, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelEstadisticas() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(COLOR_PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Panel de gráfica
        PanelRedondeado panelGrafica = new PanelRedondeado(new BorderLayout());
        panelGrafica.setBackground(Color.WHITE);
        panelGrafica.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panelEstadisticasTiempos = new PanelEstadisticas(
                "Distribución de Tiempos CPU", "Procesos");

        panelGrafica.add(panelEstadisticasTiempos, BorderLayout.CENTER);

        // Panel de resumen
        JPanel panelResumen = crearPanelResumen();

        panel.add(panelGrafica, BorderLayout.CENTER);
        panel.add(panelResumen, BorderLayout.EAST);

        return panel;
    }

    private JPanel crearPanelResumen() {
        JPanel panel = new PanelRedondeado();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setPreferredSize(new Dimension(250, 0));

        JLabel titulo = new JLabel("📈 Resumen");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(COLOR_TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titulo);
        panel.add(Box.createVerticalStrut(20));

        // Información del cliente
        agregarItemResumen(panel, "Cliente:", idCliente);
        agregarItemResumen(panel, "Servidor:", ipServidor);
        agregarItemResumen(panel, "Total a enviar:", String.valueOf(numProcesos));

        panel.add(Box.createVerticalStrut(20));

        // Separador
        JSeparator separador = new JSeparator();
        separador.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        panel.add(separador);

        panel.add(Box.createVerticalStrut(20));

        // Métricas
        agregarItemResumen(panel, "Tasa de aceptación:", "0%");
        agregarItemResumen(panel, "Tiempo CPU promedio:", "0.0s");

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private void agregarItemResumen(JPanel panel, String etiqueta, String valor) {
        JPanel item = new JPanel(new BorderLayout(5, 5));
        item.setOpaque(false);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelEtiqueta = new JLabel(etiqueta);
        labelEtiqueta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelEtiqueta.setForeground(COLOR_TEXTO_CLARO);

        JLabel labelValor = new JLabel(valor);
        labelValor.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelValor.setForeground(COLOR_TEXTO);

        item.add(labelEtiqueta, BorderLayout.WEST);
        item.add(labelValor, BorderLayout.EAST);

        panel.add(item);
        panel.add(Box.createVerticalStrut(5));
    }

    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        // Barra de progreso
        JPanel panelProgreso = new PanelRedondeado(new BorderLayout(10, 10));
        panelProgreso.setBackground(Color.WHITE);
        panelProgreso.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel labelProgreso = new JLabel("Progreso de Envío");
        labelProgreso.setFont(new Font("Segoe UI", Font.BOLD, 13));
        labelProgreso.setForeground(COLOR_TEXTO);

        barraProgreso = new JProgressBar(0, numProcesos);
        barraProgreso.setStringPainted(true);
        barraProgreso.setPreferredSize(new Dimension(0, 30));
        barraProgreso.setFont(new Font("Segoe UI", Font.BOLD, 12));

        panelProgreso.add(labelProgreso, BorderLayout.NORTH);
        panelProgreso.add(barraProgreso, BorderLayout.CENTER);

        // Log
        JPanel panelLog = new PanelRedondeado(new BorderLayout(5, 5));
        panelLog.setBackground(Color.WHITE);
        panelLog.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelLog.setPreferredSize(new Dimension(0, 120));

        JLabel tituloLog = new JLabel("📜 Registro de Actividad");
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

        JPanel panelContenedor = new JPanel(new GridLayout(2, 1, 0, 10));
        panelContenedor.setBackground(COLOR_FONDO);
        panelContenedor.add(panelProgreso);
        panelContenedor.add(panelLog);

        panel.add(panelContenedor, BorderLayout.CENTER);

        return panel;
    }

    public void actualizarEstado(String estado, Color color) {
        SwingUtilities.invokeLater(() -> {
            etiquetaEstado.actualizarEstado(estado, color);
        });
    }

    public void agregarLog(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = java.time.LocalTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
            areaLog.append(String.format("[%s] %s\n", timestamp, mensaje));
            areaLog.setCaretPosition(areaLog.getDocument().getLength());
        });
    }

    public void notificarProcesoEnviado(int numero, double tiempoCPU,
                                        boolean aceptado, int posicion) {
        SwingUtilities.invokeLater(() -> {
            procesosEnviados++;
            if (aceptado) {
                procesosAceptados++;
            } else {
                procesosRechazados++;
            }
            tiempoCPUTotal += tiempoCPU;

            // Actualizar tarjetas
            tarjetaEnviados.actualizarValor(String.valueOf(procesosEnviados));
            tarjetaAceptados.actualizarValor(String.valueOf(procesosAceptados));
            tarjetaRechazados.actualizarValor(String.valueOf(procesosRechazados));
            tarjetaTiempoCPU.actualizarValor(String.format("%.1fs", tiempoCPUTotal));

            // Actualizar barra de progreso
            barraProgreso.setValue(procesosEnviados);
            barraProgreso.setString(String.format("%d/%d (%.1f%%)",
                    procesosEnviados, numProcesos,
                    (procesosEnviados * 100.0 / numProcesos)));

            // Agregar a tabla
            String estado = aceptado ? "✅ Aceptado" : "❌ Rechazado";
            String posicionStr = aceptado ? String.valueOf(posicion) : "-";
            String hora = java.time.LocalTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));

            Object[] fila = {
                    numero,
                    "Proceso_" + numero,
                    String.format("%.2f s", tiempoCPU),
                    estado,
                    posicionStr,
                    hora
            };
            modeloProcesos.addRow(fila);

            // Scroll a última fila
            tablaProcesos.scrollRectToVisible(
                    tablaProcesos.getCellRect(modeloProcesos.getRowCount() - 1, 0, true));

            // Log
            if (aceptado) {
                agregarLog("✅ Proceso " + numero + " aceptado (Pos: " + posicion + ")");
            } else {
                agregarLog("⏳ Proceso " + numero + " en espera (planificación no iniciada)");
            }
        });
    }

    public void mostrarResumenFinal() {
        SwingUtilities.invokeLater(() -> {
            // Crear ventana de resumen
            JDialog dialogo = new JDialog(this, "📊 Resumen Final", true);
            dialogo.setSize(500, 400);
            dialogo.setLocationRelativeTo(this);
            dialogo.setLayout(new BorderLayout(15, 15));
            dialogo.getContentPane().setBackground(COLOR_FONDO);

            // Panel de contenido
            JPanel panelContenido = new PanelRedondeado();
            panelContenido.setLayout(new BoxLayout(panelContenido, BoxLayout.Y_AXIS));
            panelContenido.setBackground(Color.WHITE);
            panelContenido.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            // Título
            JLabel titulo = new JLabel("✅ Envío Completado");
            titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
            titulo.setForeground(COLOR_EXITO);
            titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

            panelContenido.add(titulo);
            panelContenido.add(Box.createVerticalStrut(20));

            // Resumen
            JTextArea areaResumen = new JTextArea();
            areaResumen.setEditable(false);
            areaResumen.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            areaResumen.setBackground(new Color(249, 250, 251));
            areaResumen.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            StringBuilder resumen = new StringBuilder();
            resumen.append("Cliente: ").append(idCliente).append("\n\n");
            resumen.append("Procesos enviados: ").append(procesosEnviados).append("/").append(numProcesos).append("\n");
            resumen.append("Procesos aceptados: ").append(procesosAceptados).append("\n");
            resumen.append("Procesos rechazados: ").append(procesosRechazados).append("\n\n");
            resumen.append("Tiempo CPU total: ").append(String.format("%.2f segundos\n", tiempoCPUTotal));

            if (procesosEnviados > 0) {
                double promedio = tiempoCPUTotal / procesosEnviados;
                resumen.append("Tiempo CPU promedio: ").append(String.format("%.2f segundos\n", promedio));

                double tasaAceptacion = (procesosAceptados * 100.0) / procesosEnviados;
                resumen.append("Tasa de aceptación: ").append(String.format("%.1f%%\n", tasaAceptacion));
            }

            areaResumen.setText(resumen.toString());

            JScrollPane scroll = new JScrollPane(areaResumen);
            scroll.setBorder(null);
            scroll.setAlignmentX(Component.CENTER_ALIGNMENT);

            panelContenido.add(scroll);
            panelContenido.add(Box.createVerticalStrut(15));

            // Botón cerrar
            JButton btnCerrar = new JButton("Cerrar");
            btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 13));
            btnCerrar.setForeground(Color.WHITE);
            btnCerrar.setBackground(COLOR_PRIMARIO);
            btnCerrar.setFocusPainted(false);
            btnCerrar.setBorderPainted(false);
            btnCerrar.setPreferredSize(new Dimension(150, 40));
            btnCerrar.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnCerrar.addActionListener(e -> dialogo.dispose());

            panelContenido.add(btnCerrar);

            dialogo.add(panelContenido, BorderLayout.CENTER);
            dialogo.setVisible(true);
        });
    }
}