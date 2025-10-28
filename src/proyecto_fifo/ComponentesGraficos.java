package proyecto_fifo;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List; // <-- CORRECCIÓN 1: Resuelve la ambigüedad

/**
 * Componentes gráficos personalizados para la visualización del sistema FIFO.
 */
public class ComponentesGraficos {

    // Paleta de colores moderna
    public static final Color COLOR_FONDO = new Color(240, 242, 245);
    public static final Color COLOR_PANEL = Color.WHITE;
    public static final Color COLOR_PRIMARIO = new Color(37, 99, 235);
    public static final Color COLOR_SECUNDARIO = new Color(99, 102, 241);
    public static final Color COLOR_EXITO = new Color(34, 197, 94);
    public static final Color COLOR_ADVERTENCIA = new Color(234, 179, 8);
    public static final Color COLOR_ERROR = new Color(239, 68, 68);
    public static final Color COLOR_ESPERA = new Color(251, 191, 36);
    public static final Color COLOR_EJECUTANDO = new Color(59, 130, 246);
    public static final Color COLOR_COMPLETADO = new Color(34, 197, 94);
    public static final Color COLOR_TEXTO = new Color(51, 65, 85);
    public static final Color COLOR_TEXTO_CLARO = new Color(100, 116, 139);

    /**
     * Panel personalizado con bordes redondeados
     */
    public static class PanelRedondeado extends JPanel {
        private int radio = 15;

        public PanelRedondeado() {
            super();
            setOpaque(false);
        }

        public PanelRedondeado(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radio, radio));

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Barra de progreso personalizada con animación
     */
    public static class BarraProgresoProceso extends JPanel {
        private double progreso = 0.0;
        private String texto = "";
        private Color colorBarra = COLOR_PRIMARIO;
        private Timer animadorProgreso;
        private double progresoObjetivo = 0.0;

        public BarraProgresoProceso() {
            setPreferredSize(new Dimension(300, 30));
            setOpaque(false);

            // Animador suave de progreso
            animadorProgreso = new Timer(20, e -> {
                if (Math.abs(progreso - progresoObjetivo) > 0.01) {
                    progreso += (progresoObjetivo - progreso) * 0.1;
                    repaint();
                }
            });
            animadorProgreso.start();
        }

        public void setProgreso(double p) {
            this.progresoObjetivo = Math.max(0, Math.min(1, p));
        }

        public void setTexto(String t) {
            this.texto = t;
            repaint();
        }

        public void setColorBarra(Color c) {
            this.colorBarra = c;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            // Fondo
            g2.setColor(new Color(229, 231, 235));
            g2.fill(new RoundRectangle2D.Float(0, 0, width, height, height, height));

            // Barra de progreso
            int anchoProgreso = (int) (width * progreso);
            if (anchoProgreso > 0) {
                g2.setColor(colorBarra);
                g2.fill(new RoundRectangle2D.Float(0, 0, anchoProgreso, height, height, height));
            }

            // Texto
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int textoX = (width - fm.stringWidth(texto)) / 2;
            int textoY = (height + fm.getAscent() - fm.getDescent()) / 2;

            // Sombra del texto
            g2.setColor(new Color(0, 0, 0, 100));
            g2.drawString(texto, textoX + 1, textoY + 1);

            // Texto
            g2.setColor(progreso > 0.3 ? Color.WHITE : COLOR_TEXTO);
            g2.drawString(texto, textoX, textoY);

            g2.dispose();
        }
    }

    /**
     * Panel de Diagrama de Gantt animado
     */
    public static class PanelGantt extends JPanel {
        private List<FilaGantt> filas = new ArrayList<>();
        private long tiempoInicio = 0;
        private long tiempoActual = 0;
        private int margenIzquierdo = 150;
        private int altoFila = 40;
        private int espacioFila = 10;
        private Timer animador;

        public static class FilaGantt {
            String nombreProceso;
            String cliente;
            long tiempoLlegada;
            long tiempoInicio;
            long tiempoFin;
            boolean enEjecucion;
            Color color;

            public FilaGantt(String nombre, String cliente, long llegada, Color color) {
                this.nombreProceso = nombre;
                this.cliente = cliente;
                this.tiempoLlegada = llegada;
                this.tiempoInicio = -1;
                this.tiempoFin = -1;
                this.enEjecucion = false;
                this.color = color;
            }
        }

        public PanelGantt() {
            setBackground(COLOR_PANEL);
            setPreferredSize(new Dimension(800, 400));

            // Animador para actualizar el tiempo actual
            animador = new Timer(50, e -> {
                tiempoActual = System.currentTimeMillis();
                repaint();
            });
            animador.start();
        }

        public void agregarProceso(String nombre, String cliente, Color color) {
            if (tiempoInicio == 0) {
                tiempoInicio = System.currentTimeMillis();
            }
            FilaGantt fila = new FilaGantt(nombre, cliente, System.currentTimeMillis(), color);
            filas.add(fila);
            actualizarTamano();
            repaint();
        }

        public void iniciarProceso(String nombre) {
            for (FilaGantt fila : filas) {
                if (fila.nombreProceso.equals(nombre)) {
                    fila.tiempoInicio = System.currentTimeMillis();
                    fila.enEjecucion = true;
                    break;
                }
            }
            repaint();
        }

        public void finalizarProceso(String nombre) {
            for (FilaGantt fila : filas) {
                if (fila.nombreProceso.equals(nombre)) {
                    fila.tiempoFin = System.currentTimeMillis();
                    fila.enEjecucion = false;
                    break;
                }
            }
            repaint();
        }

        public void limpiar() {
            filas.clear();
            tiempoInicio = 0;
            tiempoActual = 0;
            repaint();
        }

        private void actualizarTamano() {
            int altoNecesario = filas.size() * (altoFila + espacioFila) + 50;
            setPreferredSize(new Dimension(800, Math.max(400, altoNecesario)));
            revalidate();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (filas.isEmpty()) {
                g2.setColor(COLOR_TEXTO_CLARO);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                String msg = "Sin procesos todavía...";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg,
                        (getWidth() - fm.stringWidth(msg)) / 2,
                        getHeight() / 2);
                g2.dispose();
                return;
            }

            long duracionTotal = Math.max(1000, tiempoActual - tiempoInicio);
            int anchoGrafico = getWidth() - margenIzquierdo - 50;
            double escala = (double) anchoGrafico / duracionTotal;

            // Título
            g2.setColor(COLOR_TEXTO);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString("Diagrama de Gantt - Tiempo Real", 10, 25);

            // Línea de tiempo actual
            int xActual = margenIzquierdo + (int) ((tiempoActual - tiempoInicio) * escala);
            g2.setColor(COLOR_ERROR);
            g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    0, new float[]{5, 5}, 0));
            g2.drawLine(xActual, 40, xActual, getHeight() - 10);

            // Dibujar cada proceso
            int y = 50;
            for (FilaGantt fila : filas) {
                dibujarFilaProceso(g2, fila, y, escala);
                y += altoFila + espacioFila;
            }

            g2.dispose();
        }

        private void dibujarFilaProceso(Graphics2D g2, FilaGantt fila, int y, double escala) {
            // Nombre del proceso
            g2.setColor(COLOR_TEXTO);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.drawString(fila.nombreProceso, 10, y + 15);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(COLOR_TEXTO_CLARO);
            g2.drawString(fila.cliente, 10, y + 30);

            // Calcular posiciones
            int xLlegada = margenIzquierdo + (int) ((fila.tiempoLlegada - tiempoInicio) * escala);

            if (fila.tiempoInicio > 0) {
                int xInicio = margenIzquierdo + (int) ((fila.tiempoInicio - tiempoInicio) * escala);

                // Barra de espera (llegada a inicio)
                g2.setColor(new Color(COLOR_ESPERA.getRed(), COLOR_ESPERA.getGreen(),
                        COLOR_ESPERA.getBlue(), 150));
                int anchoEspera = xInicio - xLlegada;
                g2.fill(new RoundRectangle2D.Float(xLlegada, y, anchoEspera, altoFila - 5, 10, 10));

                if (fila.tiempoFin > 0) {
                    // Proceso completado
                    int xFin = margenIzquierdo + (int) ((fila.tiempoFin - tiempoInicio) * escala);
                    int anchoEjecucion = xFin - xInicio;

                    // Barra de ejecución
                    g2.setColor(fila.color);
                    g2.fill(new RoundRectangle2D.Float(xInicio, y, anchoEjecucion,
                            altoFila - 5, 10, 10));

                    // Texto de tiempo
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    String tiempo = String.format("%.1fs", (fila.tiempoFin - fila.tiempoInicio) / 1000.0);
                    FontMetrics fm = g2.getFontMetrics();
                    if (anchoEjecucion > fm.stringWidth(tiempo) + 10) {
                        g2.drawString(tiempo, xInicio + (anchoEjecucion - fm.stringWidth(tiempo)) / 2,
                                y + altoFila / 2 + 4);
                    }

                } else if (fila.enEjecucion) {
                    // Proceso en ejecución (animado)
                    int xActual = margenIzquierdo + (int) ((tiempoActual - tiempoInicio) * escala);
                    int anchoEjecucion = xActual - xInicio;

                    // Gradiente animado
                    GradientPaint gp = new GradientPaint(
                            xInicio, y, fila.color,
                            xActual, y, fila.color.brighter()
                    );
                    g2.setPaint(gp);
                    g2.fill(new RoundRectangle2D.Float(xInicio, y, anchoEjecucion,
                            altoFila - 5, 10, 10));

                    // Indicador de ejecución
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g2.drawString("▶ Ejecutando...", xInicio + 10, y + altoFila / 2 + 4);
                }
            } else {
                // Proceso en espera (no ha iniciado)
                int xActual = margenIzquierdo + (int) ((tiempoActual - tiempoInicio) * escala);
                int anchoEspera = xActual - xLlegada;

                g2.setColor(new Color(COLOR_ADVERTENCIA.getRed(), COLOR_ADVERTENCIA.getGreen(),
                        COLOR_ADVERTENCIA.getBlue(), 100));
                g2.fill(new RoundRectangle2D.Float(xLlegada, y, anchoEspera, altoFila - 5, 10, 10));

                g2.setColor(COLOR_TEXTO_CLARO);
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 10));
                g2.drawString("⏳ En cola...", xLlegada + 5, y + altoFila / 2 + 4);
            }
        }
    }

    /**
     * Panel de estadísticas con gráfico de barras
     */
    public static class PanelEstadisticas extends JPanel {
        private Map<String, Integer> datos = new LinkedHashMap<>();
        private String titulo = "Estadísticas";
        private String etiquetaValor = "Procesos";
        private int valorMaximo = 0;

        public PanelEstadisticas(String titulo, String etiqueta) {
            this.titulo = titulo;
            this.etiquetaValor = etiqueta;
            setBackground(COLOR_PANEL);
            setPreferredSize(new Dimension(300, 200));
        }

        public void actualizarDatos(Map<String, Integer> nuevosDatos) {
            this.datos = new LinkedHashMap<>(nuevosDatos);
            valorMaximo = datos.values().stream().max(Integer::compare).orElse(1);
            repaint();
        }

        public void agregarDato(String etiqueta, int valor) {
            datos.put(etiqueta, valor);
            valorMaximo = Math.max(valorMaximo, valor);
            repaint();
        }

        public void limpiar() {
            datos.clear();
            valorMaximo = 0;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Título
            g2.setColor(COLOR_TEXTO);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString(titulo, 10, 20);

            if (datos.isEmpty()) {
                g2.setColor(COLOR_TEXTO_CLARO);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.drawString("Sin datos todavía...", 10, getHeight() / 2);
                g2.dispose();
                return;
            }

            // Dibujar barras
            int y = 40;
            int altoBarra = 25;
            int espacioBarra = 10;
            int anchoDisponible = getWidth() - 150;

            Color[] colores = {COLOR_PRIMARIO, COLOR_SECUNDARIO, COLOR_EXITO,
                    COLOR_ADVERTENCIA, COLOR_EJECUTANDO};
            int colorIndex = 0;

            for (Map.Entry<String, Integer> entry : datos.entrySet()) {
                String etiqueta = entry.getKey();
                int valor = entry.getValue();

                // Etiqueta
                g2.setColor(COLOR_TEXTO);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.drawString(etiqueta, 10, y + altoBarra / 2 + 5);

                // Barra
                int anchoBarra = valorMaximo > 0 ?
                        (int) ((double) valor / valorMaximo * anchoDisponible) : 0;

                Color colorBarra = colores[colorIndex % colores.length];
                g2.setColor(new Color(colorBarra.getRed(), colorBarra.getGreen(),
                        colorBarra.getBlue(), 200));
                g2.fill(new RoundRectangle2D.Float(140, y, anchoBarra, altoBarra, 10, 10));

                // Valor
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String textoValor = String.valueOf(valor);
                if (anchoBarra > 30) {
                    g2.drawString(textoValor, 145, y + altoBarra / 2 + 5);
                } else {
                    g2.setColor(COLOR_TEXTO);
                    g2.drawString(textoValor, 145 + anchoBarra + 5, y + altoBarra / 2 + 5);
                }

                y += altoBarra + espacioBarra;
                colorIndex++;
            }

            g2.dispose();
        }
    }

    /**
     * Etiqueta de estado con ícono
     */
    public static class EtiquetaEstado extends JLabel {
        public EtiquetaEstado(String texto, Color color) {
            super("● " + texto);
            setForeground(color);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
        }

        public void actualizarEstado(String texto, Color color) {
            setText("● " + texto);
            setForeground(color);
        }
    }

    /**
     * Tarjeta de información con valor grande
     */
    public static class TarjetaInfo extends PanelRedondeado {
        private JLabel labelTitulo;
        private JLabel labelValor;
        private JLabel labelSubtitulo;

        public TarjetaInfo(String titulo, String valorInicial, Color colorFondo) {
            setLayout(new BorderLayout(10, 5));
            setBackground(colorFondo);
            setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

            // Título
            labelTitulo = new JLabel(titulo);
            labelTitulo.setForeground(Color.WHITE);
            labelTitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            // Valor
            labelValor = new JLabel(valorInicial);
            labelValor.setForeground(Color.WHITE);
            labelValor.setFont(new Font("Segoe UI", Font.BOLD, 32));

            // Subtítulo
            labelSubtitulo = new JLabel(" ");
            labelSubtitulo.setForeground(new Color(255, 255, 255, 180));
            labelSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 11));

            JPanel panelCentro = new JPanel();
            panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
            panelCentro.setOpaque(false);
            panelCentro.add(labelTitulo);
            panelCentro.add(Box.createVerticalStrut(5));
            panelCentro.add(labelValor);
            panelCentro.add(labelSubtitulo);

            add(panelCentro, BorderLayout.CENTER);
        }

        public void actualizarValor(String valor) {
            labelValor.setText(valor);
        }

        public void actualizarSubtitulo(String subtitulo) {
            labelSubtitulo.setText(subtitulo);
        }
    }

    /**
     * Tabla personalizada con estilo
     */
    public static JTable crearTablaEstilizada(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setRowHeight(30);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));

        // Header
        JTableHeader header = tabla.getTableHeader();
        header.setBackground(COLOR_PRIMARIO);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        // Alternar colores de filas
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 251));
                }
                return c;
            }
        });

        return tabla;
    }
}