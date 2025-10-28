package proyecto_fifo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representa un proceso en el sistema de planificación FIFO.
 * Contiene todos los parámetros necesarios para el cálculo de métricas.
 */
public class Proceso implements Serializable {
    private static final long serialVersionUID = 1L;

    // Identificación
    private String nombreProceso;
    private String idCliente;
    private String ipCliente;

    // Tiempos (en milisegundos para precisión, mostrados en segundos)
    private long tiempoCreacion;        // C - Tiempo que tarda proceso Nuevo -> Listo
    private long tiempoCPU;             // t - Tiempo de ejecución del proceso
    private long tiempoLlegada;         // Momento en que llegó al servidor
    private long tiempoInicio;          // Momento en que empezó a ejecutarse
    private long tiempoFinalizacion;    // F - Tiempo en que terminó

    // Estados
    private EstadoProceso estado;
    private int posicionEnCola;

    // Tiempos calculados
    private long tiempoEspera;          // E - Tiempo en estado Listo
    private long tiempoRespuesta;       // F - Tiempo total para completar
    private double penalizacion;        // P - F/t

    public enum EstadoProceso {
        NUEVO,          // Recién creado
        LISTO,          // En cola esperando
        EJECUTANDO,     // Actualmente en ejecución
        TERMINADO       // Completado
    }

    /**
     * Constructor principal
     */
    public Proceso(String nombreProceso, String idCliente, String ipCliente,
                   long tiempoCPU, long tiempoCreacion) {
        this.nombreProceso = nombreProceso;
        this.idCliente = idCliente;
        this.ipCliente = ipCliente;
        this.tiempoCPU = tiempoCPU;
        this.tiempoCreacion = tiempoCreacion;
        this.tiempoLlegada = System.currentTimeMillis();
        this.estado = EstadoProceso.NUEVO;
        this.posicionEnCola = -1;
    }

    /**
     * Marca el proceso como listo y en cola
     */
    public void marcarComoListo(int posicion) {
        this.estado = EstadoProceso.LISTO;
        this.posicionEnCola = posicion;
    }

    /**
     * Inicia la ejecución del proceso
     */
    public void iniciarEjecucion() {
        this.estado = EstadoProceso.EJECUTANDO;
        this.tiempoInicio = System.currentTimeMillis();
    }

    /**
     * Finaliza la ejecución y calcula métricas
     */
    public void finalizarEjecucion() {
        this.estado = EstadoProceso.TERMINADO;
        this.tiempoFinalizacion = System.currentTimeMillis();
        calcularMetricas();
    }

    /**
     * Calcula las métricas del proceso según las fórmulas:
     * - F = t + E (Finalización = CPU + Espera)
     * - E = F - t (Espera = Finalización - CPU)
     * - P = F/t (Penalización = Finalización / CPU)
     */
    private void calcularMetricas() {
        // Tiempo desde llegada hasta finalización (en ms)
        long tiempoTotal = tiempoFinalizacion - tiempoLlegada;

        // Tiempo de espera = Tiempo total - Tiempo de ejecución - Tiempo de creación
        this.tiempoEspera = tiempoTotal - tiempoCPU - tiempoCreacion;
        if (this.tiempoEspera < 0) this.tiempoEspera = 0;

        // Tiempo de respuesta = Tiempo total (F)
        this.tiempoRespuesta = tiempoTotal;

        // Penalización = F / t
        if (tiempoCPU > 0) {
            this.penalizacion = (double) tiempoRespuesta / tiempoCPU;
        } else {
            this.penalizacion = 1.0;
        }
    }

    // ==================== GETTERS Y SETTERS ====================

    public String getNombreProceso() {
        return nombreProceso;
    }

    public String getIdCliente() {
        return idCliente;
    }

    public String getIpCliente() {
        return ipCliente;
    }

    public long getTiempoCPU() {
        return tiempoCPU;
    }

    public long getTiempoCPUSegundos() {
        return tiempoCPU / 1000;
    }

    public long getTiempoCreacion() {
        return tiempoCreacion;
    }

    public long getTiempoCreacionSegundos() {
        return tiempoCreacion / 1000;
    }

    public long getTiempoLlegada() {
        return tiempoLlegada;
    }

    public long getTiempoInicio() {
        return tiempoInicio;
    }

    public long getTiempoFinalizacion() {
        return tiempoFinalizacion;
    }

    public EstadoProceso getEstado() {
        return estado;
    }

    public void setEstado(EstadoProceso estado) {
        this.estado = estado;
    }

    public int getPosicionEnCola() {
        return posicionEnCola;
    }

    public void setPosicionEnCola(int posicion) {
        this.posicionEnCola = posicion;
    }

    public long getTiempoEspera() {
        return tiempoEspera;
    }

    public long getTiempoEsperaSegundos() {
        return tiempoEspera / 1000;
    }

    public long getTiempoRespuesta() {
        return tiempoRespuesta;
    }

    public long getTiempoRespuestaSegundos() {
        return tiempoRespuesta / 1000;
    }

    public double getPenalizacion() {
        return penalizacion;
    }

    /**
     * Tiempo transcurrido desde la llegada (en segundos)
     */
    public long getTiempoTranscurridoSegundos() {
        long actual = System.currentTimeMillis();
        return (actual - tiempoLlegada) / 1000;
    }

    /**
     * Representación en String del proceso
     */
    @Override
    public String toString() {
        return String.format("Proceso[%s | Cliente: %s | CPU: %ds | Estado: %s]",
                nombreProceso, idCliente, getTiempoCPUSegundos(), estado);
    }

    /**
     * Información detallada del proceso
     */
    public String toStringDetallado() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Proceso: %s\n", nombreProceso));
        sb.append(String.format("  Cliente: %s (IP: %s)\n", idCliente, ipCliente));
        sb.append(String.format("  Tiempo CPU (t): %d ms (%.2f s)\n",
                tiempoCPU, tiempoCPU / 1000.0));
        sb.append(String.format("  Estado: %s\n", estado));

        if (estado == EstadoProceso.LISTO) {
            sb.append(String.format("  Posición en cola: %d\n", posicionEnCola));
        }

        if (estado == EstadoProceso.TERMINADO) {
            sb.append(String.format("  Tiempo Espera (E): %d ms (%.2f s)\n",
                    tiempoEspera, tiempoEspera / 1000.0));
            sb.append(String.format("  Tiempo Respuesta (F): %d ms (%.2f s)\n",
                    tiempoRespuesta, tiempoRespuesta / 1000.0));
            sb.append(String.format("  Penalización (P): %.2f\n", penalizacion));
        }

        return sb.toString();
    }
}