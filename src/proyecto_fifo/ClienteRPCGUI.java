package proyecto_fifo;

import org.apache.xmlrpc.client.XmlRpcClient;
import org.apache.xmlrpc.client.XmlRpcClientConfigImpl;
import org.apache.xmlrpc.XmlRpcException;
import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.net.InetAddress;
import java.util.*;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Cliente RPC con interfaz gráfica.
 *
 * CORRECCIONES APLICADAS:
 * - Timeouts aumentados a 30s/60s para mayor estabilidad
 * - Correcciones para renderizado de botones en macOS (setOpaque y setContentAreaFilled)
 * - Propiedades del sistema para macOS
 * - Configuraciones adicionales para estabilidad de conexión
 */
public class ClienteRPCGUI {
    private static InterfazClienteGUI interfaz;

    /**
     * Diálogo de configuración inicial
     */
    static class DialogoConfiguracion extends JDialog {
        private JTextField campoIP;
        private JTextField campoID;
        private JSpinner spinnerProcesos;
        private JRadioButton radioAutomatico;
        private JRadioButton radioManual;
        private boolean confirmado = false;

        public DialogoConfiguracion(JFrame padre) {
            super(padre, "⚙️ Configuración del Cliente", true);
            setSize(500, 450);
            setLocationRelativeTo(padre);
            setLayout(new BorderLayout(15, 15));
            getContentPane().setBackground(ComponentesGraficos.COLOR_FONDO);
            crearInterfaz();
        }

        private void crearInterfaz() {
            // Panel principal
            JPanel panelPrincipal = new ComponentesGraficos.PanelRedondeado();
            panelPrincipal.setLayout(new BoxLayout(panelPrincipal, BoxLayout.Y_AXIS));
            panelPrincipal.setBackground(Color.WHITE);
            panelPrincipal.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

            // Título
            JLabel titulo = new JLabel("⚙️ Configurar Cliente");
            titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
            titulo.setForeground(ComponentesGraficos.COLOR_TEXTO);
            titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
            panelPrincipal.add(titulo);
            panelPrincipal.add(Box.createVerticalStrut(25));

            // IP del servidor
            panelPrincipal.add(crearCampo("🌐 IP del Servidor:",
                    campoIP = new JTextField("localhost", 20)));
            panelPrincipal.add(Box.createVerticalStrut(15));

            // ID del cliente
            panelPrincipal.add(crearCampo("🆔 Tu Identificador:",
                    campoID = new JTextField(20)));
            panelPrincipal.add(Box.createVerticalStrut(15));

            // Número de procesos
            SpinnerNumberModel modeloSpinner = new SpinnerNumberModel(5, 1, 50, 1);
            spinnerProcesos = new JSpinner(modeloSpinner);
            spinnerProcesos.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            ((JSpinner.DefaultEditor) spinnerProcesos.getEditor()).getTextField()
                    .setHorizontalAlignment(JTextField.CENTER);
            panelPrincipal.add(crearCampo("📊 Número de Procesos:", spinnerProcesos));
            panelPrincipal.add(Box.createVerticalStrut(15));

            // Modo de configuración
            JLabel labelModo = new JLabel("⚙️ Modo de Configuración:");
            labelModo.setFont(new Font("Segoe UI", Font.BOLD, 13));
            labelModo.setForeground(ComponentesGraficos.COLOR_TEXTO);
            labelModo.setAlignmentX(Component.LEFT_ALIGNMENT);

            radioAutomatico = new JRadioButton("🎲 Automático (tiempos aleatorios)");
            radioAutomatico.setSelected(true);
            radioAutomatico.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            radioAutomatico.setOpaque(false);

            radioManual = new JRadioButton("✍️ Manual (ingresar cada tiempo)");
            radioManual.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            radioManual.setOpaque(false);

            ButtonGroup grupo = new ButtonGroup();
            grupo.add(radioAutomatico);
            grupo.add(radioManual);

            panelPrincipal.add(labelModo);
            panelPrincipal.add(Box.createVerticalStrut(8));
            panelPrincipal.add(radioAutomatico);
            panelPrincipal.add(radioManual);
            panelPrincipal.add(Box.createVerticalStrut(25));

            // Botones
            JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
            panelBotones.setOpaque(false);

            JButton btnCancelar = crearBoton("❌ Cancelar", ComponentesGraficos.COLOR_ERROR);
            btnCancelar.addActionListener(e -> {
                confirmado = false;
                dispose();
            });

            JButton btnConectar = crearBoton("✅ Conectar", ComponentesGraficos.COLOR_EXITO);
            btnConectar.addActionListener(e -> {
                if (validar()) {
                    confirmado = true;
                    dispose();
                }
            });

            panelBotones.add(btnCancelar);
            panelBotones.add(btnConectar);

            panelPrincipal.add(panelBotones);

            add(panelPrincipal, BorderLayout.CENTER);
        }

        private JPanel crearCampo(String etiqueta, JComponent campo) {
            JPanel panel = new JPanel(new BorderLayout(10, 5));
            panel.setOpaque(false);
            panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            panel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel label = new JLabel(etiqueta);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(ComponentesGraficos.COLOR_TEXTO);

            if (campo instanceof JTextField) {
                ((JTextField) campo).setFont(new Font("Segoe UI", Font.PLAIN, 14));
                campo.setPreferredSize(new Dimension(0, 35));
            } else if (campo instanceof JSpinner) {
                campo.setPreferredSize(new Dimension(100, 35));
            }

            panel.add(label, BorderLayout.NORTH);
            panel.add(campo, BorderLayout.CENTER);

            return panel;
        }

        private JButton crearBoton(String texto, Color color) {
            JButton boton = new JButton(texto);
            boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
            boton.setForeground(Color.WHITE);
            boton.setBackground(color);
            boton.setFocusPainted(false);
            boton.setBorderPainted(false);
            boton.setPreferredSize(new Dimension(150, 40));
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

        private boolean validar() {
            if (campoIP.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Por favor ingresa la IP del servidor",
                        "Error de validación",
                        JOptionPane.ERROR_MESSAGE);
                return false;
            }

            if (campoID.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Por favor ingresa tu identificador",
                        "Error de validación",
                        JOptionPane.ERROR_MESSAGE);
                return false;
            }

            return true;
        }

        public String getIPServidor() { return campoIP.getText().trim(); }
        public String getIDCliente() { return campoID.getText().trim(); }
        public int getNumProcesos() { return (Integer) spinnerProcesos.getValue(); }
        public boolean esModoAutomatico() { return radioAutomatico.isSelected(); }
        public boolean isConfirmado() { return confirmado; }
    }

    /**
     * Hilo que ejecuta el cliente RPC
     */
    static class HiloCliente extends Thread {
        private String idCliente;
        private String ipServidor;
        private int numProcesos;
        private boolean modoAutomatico;
        private XmlRpcClient client;
        private String ipCliente;

        // *** TIMEOUTS AUMENTADOS PARA MEJOR ESTABILIDAD ***
        private static final int CONNECTION_TIMEOUT = 30000;  // 30 segundos (antes: 5s)
        private static final int REPLY_TIMEOUT = 60000;       // 60 segundos (antes: 15s)

        public HiloCliente(String idCliente, String ipServidor,
                           int numProcesos, boolean modoAutomatico) {
            this.idCliente = idCliente;
            this.ipServidor = ipServidor;
            this.numProcesos = numProcesos;
            this.modoAutomatico = modoAutomatico;
        }

        @Override
        public void run() {
            try {
                // Obtener IP local
                ipCliente = InetAddress.getLocalHost().getHostAddress();

                // Configurar cliente RPC con timeouts aumentados
                XmlRpcClientConfigImpl config = new XmlRpcClientConfigImpl();
                config.setServerURL(new URL("http://" + ipServidor + ":8080/"));
                config.setConnectionTimeout(CONNECTION_TIMEOUT);
                config.setReplyTimeout(REPLY_TIMEOUT);

                // *** CONFIGURACIONES ADICIONALES PARA ESTABILIDAD ***
                config.setEnabledForExtensions(true);
                config.setContentLengthOptional(false);

                client = new XmlRpcClient();
                client.setConfig(config);

                // Conectar
                interfaz.actualizarEstado("🔄 Conectando...", ComponentesGraficos.COLOR_ADVERTENCIA);
                interfaz.agregarLog("🔌 Conectando a " + ipServidor + "...");
                interfaz.agregarLog("⚙️ Timeouts configurados: conexión=" + (CONNECTION_TIMEOUT/1000) +
                        "s, respuesta=" + (REPLY_TIMEOUT/1000) + "s");

                boolean conectado = conectarAlServidor();

                if (!conectado) {
                    interfaz.actualizarEstado("❌ Error de conexión", ComponentesGraficos.COLOR_ERROR);
                    interfaz.agregarLog("❌ No se pudo conectar al servidor");
                    JOptionPane.showMessageDialog(interfaz,
                            "No se pudo conectar al servidor.\nVerifica que el servidor esté activo.",
                            "Error de Conexión",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                interfaz.actualizarEstado("✅ Conectado", ComponentesGraficos.COLOR_EXITO);
                interfaz.agregarLog("✅ Conectado exitosamente");

                // Esperar a que inicie la planificación
                interfaz.actualizarEstado("⏳ Esperando inicio...", ComponentesGraficos.COLOR_ADVERTENCIA);
                interfaz.agregarLog("⏳ Esperando que el servidor inicie la planificación...");

                boolean planificacionIniciada = esperarInicioPlanificacion();

                if (!planificacionIniciada) {
                    interfaz.agregarLog("⚠️ Tiempo de espera agotado");
                    return;
                }

                interfaz.actualizarEstado("📤 Enviando procesos", ComponentesGraficos.COLOR_PRIMARIO);
                interfaz.agregarLog("📤 Iniciando envío de procesos...");

                // Enviar procesos
                enviarProcesos();

                interfaz.actualizarEstado("✅ Completado", ComponentesGraficos.COLOR_EXITO);
                interfaz.agregarLog("✅ Todos los procesos enviados");

                // Desconectar
                desconectar();

                // Mostrar resumen
                interfaz.mostrarResumenFinal();

            } catch (Exception e) {
                interfaz.agregarLog("❌ Error: " + e.getMessage());
                e.printStackTrace();
                JOptionPane.showMessageDialog(interfaz,
                        "Error durante la ejecución:\n" + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        private boolean conectarAlServidor() {
            try {
                Object[] params = new Object[]{idCliente, ipCliente};
                Boolean resultado = (Boolean) client.execute("PlanificadorFIFO.conectarCliente", params);
                return resultado != null && resultado;
            } catch (Exception e) {
                return false;
            }
        }

        private boolean esperarInicioPlanificacion() {
            int intentos = 0;
            int maxIntentos = 120; // 2 minutos (aumentado desde 60 segundos)

            while (intentos < maxIntentos) {
                try {
                    Thread.sleep(1000);

                    // Intentar enviar un proceso de prueba
                    long tiempoCPU = 1000;
                    long tiempoCreacion = 100;
                    Object[] params = new Object[]{idCliente, ipCliente, tiempoCPU, tiempoCreacion};
                    Integer resultado = (Integer) client.execute("PlanificadorFIFO.enviarProceso", params);

                    if (resultado != null && resultado >= 0) {
                        // Planificación iniciada
                        interfaz.agregarLog("🚦 ¡La planificación ha iniciado!");
                        return true;
                    } else if (resultado != null && resultado == -2) {
                        interfaz.agregarLog("⚠️ La planificación ya finalizó");
                        return false;
                    }

                    intentos++;
                } catch (Exception e) {
                    intentos++;
                }
            }
            return false;
        }

        private void enviarProcesos() {
            for (int i = 1; i <= numProcesos; i++) {
                try {
                    // Generar tiempo CPU
                    long tiempoCPU;
                    if (modoAutomatico) {
                        tiempoCPU = ThreadLocalRandom.current().nextLong(1000, 5000);
                    } else {
                        tiempoCPU = 2000; // Por ahora fijo para modo manual
                    }
                    long tiempoCreacion = 100;

                    // Enviar proceso
                    Object[] params = new Object[]{idCliente, ipCliente, tiempoCPU, tiempoCreacion};
                    Integer resultado = (Integer) client.execute("PlanificadorFIFO.enviarProceso", params);

                    boolean aceptado = (resultado != null && resultado >= 0);
                    int posicion = aceptado ? resultado : -1;

                    // Notificar a interfaz
                    interfaz.notificarProcesoEnviado(i, tiempoCPU / 1000.0, aceptado, posicion);

                    // Delay entre envíos
                    Thread.sleep(ThreadLocalRandom.current().nextLong(100, 500));

                } catch (Exception e) {
                    interfaz.agregarLog("⚠️ Error al enviar proceso " + i);
                }
            }
        }

        private void desconectar() {
            try {
                Object[] params = new Object[]{idCliente};
                client.execute("PlanificadorFIFO.desconectarCliente", params);
                interfaz.agregarLog("👋 Desconectado del servidor");
            } catch (Exception e) {
                // Ignorar errores al desconectar
            }
        }
    }

    public static void main(String[] args) {
        try {
            // *** CONFIGURACIÓN ESPECIAL PARA MACOS ***
            System.setProperty("apple.laf.useScreenMenuBar", "true");
            System.setProperty("com.apple.mrj.application.apple.menu.about.name", "Cliente FIFO");

            // Usar el Look and Feel del sistema
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            SwingUtilities.invokeLater(() -> {
                // Mostrar diálogo de configuración
                DialogoConfiguracion dialogo = new DialogoConfiguracion(null);
                dialogo.setVisible(true);

                if (!dialogo.isConfirmado()) {
                    System.exit(0);
                    return;
                }

                String ipServidor = dialogo.getIPServidor();
                String idCliente = dialogo.getIDCliente();
                int numProcesos = dialogo.getNumProcesos();
                boolean modoAutomatico = dialogo.esModoAutomatico();

                // Crear interfaz
                interfaz = new InterfazClienteGUI(idCliente, ipServidor, numProcesos);
                interfaz.setVisible(true);

                // Iniciar cliente en hilo separado
                HiloCliente hiloCliente = new HiloCliente(idCliente, ipServidor,
                        numProcesos, modoAutomatico);
                hiloCliente.start();

                // Manejar cierre de ventana
                interfaz.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        int opcion = JOptionPane.showConfirmDialog(
                                interfaz,
                                "¿Deseas cerrar el cliente?",
                                "Confirmar cierre",
                                JOptionPane.YES_NO_OPTION
                        );
                        if (opcion == JOptionPane.YES_OPTION) {
                            System.exit(0);
                        }
                    }
                });
            });

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
