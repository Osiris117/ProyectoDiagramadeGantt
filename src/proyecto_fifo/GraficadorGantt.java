package proyecto_fifo;

import java.util.*;

/**
 * Genera gráficas de Gantt en formato texto para visualizar
 * la ejecución de procesos en el planificador FIFO.
 */
public class GraficadorGantt {

    /**
     * Genera y muestra un diagrama de Gantt de los procesos
     */
    public static void generarGantt(List<Proceso> procesos) {
        if (procesos.isEmpty()) {
            System.out.println("⚠️ No hay procesos para graficar.");
            return;
        }

        System.out.println("\n" + "═".repeat(80));
        System.out.println("                    📊 DIAGRAMA DE GANTT - FIFO");
        System.out.println("═".repeat(80));

        // Ordenar procesos por tiempo de inicio
        List<Proceso> procesosOrdenados = new ArrayList<>(procesos);
        procesosOrdenados.sort(Comparator.comparingLong(Proceso::getTiempoInicio));

        // Calcular tiempo de inicio y fin del sistema
        long tiempoInicio = procesosOrdenados.get(0).getTiempoLlegada();
        long tiempoFin = procesosOrdenados.stream()
                .mapToLong(Proceso::getTiempoFinalizacion)
                .max()
                .orElse(tiempoInicio);

        long duracionTotal = tiempoFin - tiempoInicio;
        int anchoGrafica = 60; // Ancho de la barra de tiempo

        // Escala: milisegundos por carácter
        double escala = (double) duracionTotal / anchoGrafica;

        System.out.println("\n⏱️  Tiempo base: " + formatearTiempoRelativo(tiempoInicio));
        System.out.println("⏱️  Duración total: " + (duracionTotal / 1000.0) + " segundos");
        System.out.println("📏 Escala: ~" + String.format("%.2f", escala / 1000.0) + " segundos por carácter\n");

        // Crear línea de tiempo
        imprimirLineaTiempo(anchoGrafica, duracionTotal);

        // Dibujar cada proceso
        for (Proceso p : procesosOrdenados) {
            dibujarProceso(p, tiempoInicio, escala, anchoGrafica);
        }

        System.out.println("─".repeat(80));

        // Leyenda
        System.out.println("\n📋 LEYENDA:");
        System.out.println("   ░░░ = Tiempo de espera");
        System.out.println("   ███ = Tiempo de ejecución (CPU)");

        System.out.println("\n═".repeat(80));
    }

    /**
     * Imprime la línea de tiempo superior
     */
    private static void imprimirLineaTiempo(int ancho, long duracionTotal) {
        System.out.println("Proceso         │ Línea de Tiempo (0 → " +
                (duracionTotal / 1000.0) + "s)");
        System.out.println("────────────────┼" + "─".repeat(ancho + 2));
    }

    /**
     * Dibuja un proceso individual en el diagrama de Gantt
     */
    private static void dibujarProceso(Proceso p, long tiempoBase,
                                       double escala, int anchoTotal) {

        // Calcular posiciones
        long inicioRelativo = p.getTiempoLlegada() - tiempoBase;
        long inicioEjecucion = p.getTiempoInicio() - tiempoBase;
        long finEjecucion = p.getTiempoFinalizacion() - tiempoBase;

        int posInicio = (int) (inicioRelativo / escala);
        int posInicioEjec = (int) (inicioEjecucion / escala);
        int posFin = (int) (finEjecucion / escala);

        // Asegurar que no exceda el ancho
        posInicio = Math.min(posInicio, anchoTotal);
        posInicioEjec = Math.min(posInicioEjec, anchoTotal);
        posFin = Math.min(posFin, anchoTotal);

        // Construir la barra
        StringBuilder barra = new StringBuilder();

        // Espacios hasta el inicio
        for (int i = 0; i < posInicio; i++) {
            barra.append(" ");
        }

        // Tiempo de espera (llegada hasta inicio de ejecución)
        for (int i = posInicio; i < posInicioEjec; i++) {
            barra.append("░");
        }

        // Tiempo de ejecución
        for (int i = posInicioEjec; i < posFin; i++) {
            barra.append("█");
        }

        // Completar con espacios
        while (barra.length() < anchoTotal) {
            barra.append(" ");
        }

        // Información del proceso
        String nombreCorto = p.getNombreProceso();
        if (nombreCorto.length() > 14) {
            nombreCorto = nombreCorto.substring(0, 11) + "...";
        }

        System.out.printf("%-15s │ %s│ E:%.1fs P:%.2f\n",
                nombreCorto,
                barra.toString(),
                p.getTiempoEspera() / 1000.0,
                p.getPenalizacion());
    }

    /**
     * Genera un gráfico simplificado de tiempos por cliente
     */
    public static void generarGraficoTiemposPorCliente(
            Map<String, PlanificadorFIFO.EstadisticasCliente> estadisticasPorIP,
            List<Proceso> procesosTerminados) {

        System.out.println("\n" + "═".repeat(70));
        System.out.println("           📊 TIEMPOS PROMEDIO POR CLIENTE");
        System.out.println("═".repeat(70));

        Map<String, Double> tiemposEsperaPorCliente = new HashMap<>();
        Map<String, Double> penalizacionPorCliente = new HashMap<>();

        for (String ip : estadisticasPorIP.keySet()) {
            List<Proceso> procesosCliente = procesosTerminados.stream()
                    .filter(p -> p.getIpCliente().equals(ip))
                    .toList();

            if (!procesosCliente.isEmpty()) {
                double tiempoEsperaPromedio = procesosCliente.stream()
                        .mapToDouble(p -> p.getTiempoEspera() / 1000.0)
                        .average()
                        .orElse(0.0);

                double penalizacionPromedio = procesosCliente.stream()
                        .mapToDouble(Proceso::getPenalizacion)
                        .average()
                        .orElse(0.0);

                tiemposEsperaPorCliente.put(ip, tiempoEsperaPromedio);
                penalizacionPorCliente.put(ip, penalizacionPromedio);
            }
        }

        // Encontrar valores máximos para escalar
        double maxEspera = tiemposEsperaPorCliente.values().stream()
                .max(Double::compare)
                .orElse(1.0);

        double maxPenalizacion = penalizacionPorCliente.values().stream()
                .max(Double::compare)
                .orElse(1.0);

        System.out.println("\n⏳ TIEMPO DE ESPERA PROMEDIO:");
        for (Map.Entry<String, Double> entry : tiemposEsperaPorCliente.entrySet()) {
            String cliente = estadisticasPorIP.get(entry.getKey()).ultimoID;
            double valor = entry.getValue();
            int longitud = (int) ((valor / maxEspera) * 40);

            System.out.printf("%-15s │%-40s│ %.2f s\n",
                    cliente,
                    "█".repeat(longitud),
                    valor);
        }

        System.out.println("\n📊 PENALIZACIÓN PROMEDIO:");
        for (Map.Entry<String, Double> entry : penalizacionPorCliente.entrySet()) {
            String cliente = estadisticasPorIP.get(entry.getKey()).ultimoID;
            double valor = entry.getValue();
            int longitud = (int) ((valor / maxPenalizacion) * 40);

            System.out.printf("%-15s │%-40s│ %.2f\n",
                    cliente,
                    "█".repeat(longitud),
                    valor);
        }

        System.out.println("═".repeat(70));
    }

    /**
     * Genera un gráfico de comparación de métricas
     */
    public static void generarGraficoComparativoMetricas(List<Proceso> procesos) {
        System.out.println("\n" + "═".repeat(70));
        System.out.println("         📊 COMPARACIÓN DE MÉTRICAS POR PROCESO");
        System.out.println("═".repeat(70));

        // Encontrar valores máximos
        double maxCPU = procesos.stream()
                .mapToDouble(p -> p.getTiempoCPU() / 1000.0)
                .max()
                .orElse(1.0);

        double maxEspera = procesos.stream()
                .mapToDouble(p -> p.getTiempoEspera() / 1000.0)
                .max()
                .orElse(1.0);

        System.out.println(String.format("\n%-15s %-20s %-20s",
                "Proceso", "CPU", "Espera"));
        System.out.println("─".repeat(70));

        for (Proceso p : procesos) {
            double cpu = p.getTiempoCPU() / 1000.0;
            double espera = p.getTiempoEspera() / 1000.0;

            int lenCPU = (int) ((cpu / maxCPU) * 15);
            int lenEspera = (int) ((espera / maxEspera) * 15);

            String nombreCorto = p.getNombreProceso();
            if (nombreCorto.length() > 14) {
                nombreCorto = nombreCorto.substring(0, 11) + "...";
            }

            System.out.printf("%-15s %-20s %-20s\n",
                    nombreCorto,
                    "█".repeat(lenCPU) + " " + String.format("%.2fs", cpu),
                    "░".repeat(lenEspera) + " " + String.format("%.2fs", espera));
        }

        System.out.println("\n📋 LEYENDA: █ = Tiempo CPU    ░ = Tiempo Espera");
        System.out.println("═".repeat(70));
    }

    /**
     * Formatea un tiempo relativo desde el inicio
     */
    private static String formatearTiempoRelativo(long timestamp) {
        return java.time.LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(timestamp),
                java.time.ZoneId.systemDefault()
        ).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
    }
}