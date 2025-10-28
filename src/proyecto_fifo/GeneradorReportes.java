package proyecto_fifo;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Genera reportes y tablas para el sistema de planificación FIFO.
 * Incluye todas las tablas requeridas en el proyecto.
 */
public class GeneradorReportes {

    /**
     * Genera el reporte final completo del servidor
     */
    public static void generarReporteFinal(List<Proceso> procesosTerminados,
                                           Map<String, PlanificadorFIFO.EstadisticasCliente> estadisticasPorIP) {

        System.out.println("\n\n" + "█".repeat(80));
        System.out.println("█" + " ".repeat(78) + "█");
        System.out.println("█" + centrar("📊 REPORTE FINAL DEL SERVIDOR - PLANIFICACIÓN FIFO", 78) + "█");
        System.out.println("█" + " ".repeat(78) + "█");
        System.out.println("█".repeat(80));

        if (procesosTerminados.isEmpty()) {
            System.out.println("\n⚠️ No se procesaron procesos.\n");
            return;
        }

        // 1. TABLA DE RESUMEN DE PROCESOS
        imprimirTablaResumenProcesos(procesosTerminados);

        // 2. TABLA DE PROCESOS (Nombre, Tiempo de ejecución, Tiempo Asignado)
        imprimirTablaProcesos(procesosTerminados);

        // 3. TABLA DE TIEMPOS DE ESPERA
        imprimirTablaTiemposEspera(procesosTerminados);

        // 4. TABLA DE TIEMPOS DE FINALIZACIÓN
        imprimirTablaTiemposFinalizacion(procesosTerminados);

        // 5. TABLA DE PENALIZACIÓN
        imprimirTablaPenalizacion(procesosTerminados);

        // 6. ESTADÍSTICAS POR CLIENTE
        imprimirEstadisticasPorCliente(estadisticasPorIP, procesosTerminados);

        // 7. ESTADÍSTICAS GLOBALES
        imprimirEstadisticasGlobales(procesosTerminados);

        System.out.println("\n" + "█".repeat(80) + "\n");
    }

    /**
     * 1. TABLA DE RESUMEN DE PROCESOS
     * (Nombre, Tiempo de petición, Tiempo de Asignación, Tiempo de Termino)
     */
    private static void imprimirTablaResumenProcesos(List<Proceso> procesos) {
        System.out.println("\n" + "═".repeat(80));
        System.out.println(centrar("📋 TABLA DE RESUMEN DE PROCESOS", 80));
        System.out.println("═".repeat(80));

        System.out.println(String.format("%-15s %-15s %-20s %-20s %-15s",
                "Proceso", "Cliente", "Tiempo Petición", "Tiempo Asignación", "Tiempo Término"));
        System.out.println("─".repeat(80));

        for (Proceso p : procesos) {
            String tiempoPeticion = formatearTiempo(p.getTiempoLlegada());
            String tiempoAsignacion = formatearTiempo(p.getTiempoInicio());
            String tiempoTermino = formatearTiempo(p.getTiempoFinalizacion());

            System.out.println(String.format("%-15s %-15s %-20s %-20s %-15s",
                    p.getNombreProceso(),
                    p.getIdCliente(),
                    tiempoPeticion,
                    tiempoAsignacion,
                    tiempoTermino));
        }
        System.out.println("═".repeat(80));
    }

    /**
     * 2. TABLA DE PROCESOS
     * (Nombre, Tiempo de ejecución, Tiempo Asignado)
     */
    private static void imprimirTablaProcesos(List<Proceso> procesos) {
        System.out.println("\n" + "═".repeat(70));
        System.out.println(centrar("⚙️ TABLA DE PROCESOS", 70));
        System.out.println("═".repeat(70));

        System.out.println(String.format("%-20s %-20s %-20s %s",
                "Proceso", "Cliente", "Tiempo CPU (t)", "Tiempo Asignado"));
        System.out.println("─".repeat(70));

        for (Proceso p : procesos) {
            System.out.println(String.format("%-20s %-20s %-20s %s",
                    p.getNombreProceso(),
                    p.getIdCliente(),
                    String.format("%.2f s", p.getTiempoCPU() / 1000.0),
                    formatearTiempo(p.getTiempoInicio())));
        }
        System.out.println("═".repeat(70));
    }

    /**
     * 3. TABLA DE TIEMPOS DE ESPERA
     */
    private static void imprimirTablaTiemposEspera(List<Proceso> procesos) {
        System.out.println("\n" + "═".repeat(70));
        System.out.println(centrar("⏳ TABLA DE TIEMPOS DE ESPERA (E)", 70));
        System.out.println("═".repeat(70));

        System.out.println(String.format("%-20s %-20s %-20s %s",
                "Proceso", "Cliente", "Tiempo Espera (E)", "Fórmula: E = F - t"));
        System.out.println("─".repeat(70));

        for (Proceso p : procesos) {
            double tiempoEsperaS = p.getTiempoEspera() / 1000.0;
            double tiempoRespuestaS = p.getTiempoRespuesta() / 1000.0;
            double tiempoCPUS = p.getTiempoCPU() / 1000.0;

            System.out.println(String.format("%-20s %-20s %-20s %s",
                    p.getNombreProceso(),
                    p.getIdCliente(),
                    String.format("%.2f s", tiempoEsperaS),
                    String.format("%.2f - %.2f", tiempoRespuestaS, tiempoCPUS)));
        }

        // Promedios
        double promedioEspera = procesos.stream()
                .mapToDouble(p -> p.getTiempoEspera() / 1000.0)
                .average()
                .orElse(0.0);

        System.out.println("─".repeat(70));
        System.out.println(String.format("%-20s %-20s %-20s",
                "", "PROMEDIO:", String.format("%.2f s", promedioEspera)));
        System.out.println("═".repeat(70));
    }

    /**
     * 4. TABLA DE TIEMPOS DE FINALIZACIÓN
     */
    private static void imprimirTablaTiemposFinalizacion(List<Proceso> procesos) {
        System.out.println("\n" + "═".repeat(70));
        System.out.println(centrar("🏁 TABLA DE TIEMPOS DE FINALIZACIÓN (F)", 70));
        System.out.println("═".repeat(70));

        System.out.println(String.format("%-20s %-20s %-20s %s",
                "Proceso", "Cliente", "Tiempo Resp. (F)", "Fórmula: F = t + E"));
        System.out.println("─".repeat(70));

        for (Proceso p : procesos) {
            double tiempoRespuestaS = p.getTiempoRespuesta() / 1000.0;
            double tiempoCPUS = p.getTiempoCPU() / 1000.0;
            double tiempoEsperaS = p.getTiempoEspera() / 1000.0;

            System.out.println(String.format("%-20s %-20s %-20s %s",
                    p.getNombreProceso(),
                    p.getIdCliente(),
                    String.format("%.2f s", tiempoRespuestaS),
                    String.format("%.2f + %.2f", tiempoCPUS, tiempoEsperaS)));
        }

        // Promedios
        double promedioFinalizacion = procesos.stream()
                .mapToDouble(p -> p.getTiempoRespuesta() / 1000.0)
                .average()
                .orElse(0.0);

        System.out.println("─".repeat(70));
        System.out.println(String.format("%-20s %-20s %-20s",
                "", "PROMEDIO:", String.format("%.2f s", promedioFinalizacion)));
        System.out.println("═".repeat(70));
    }

    /**
     * 5. TABLA DE PENALIZACIÓN
     */
    private static void imprimirTablaPenalizacion(List<Proceso> procesos) {
        System.out.println("\n" + "═".repeat(70));
        System.out.println(centrar("📊 TABLA DE PENALIZACIÓN (P)", 70));
        System.out.println("═".repeat(70));

        System.out.println(String.format("%-20s %-20s %-20s %s",
                "Proceso", "Cliente", "Penalización (P)", "Fórmula: P = F / t"));
        System.out.println("─".repeat(70));

        for (Proceso p : procesos) {
            double penalizacion = p.getPenalizacion();
            double tiempoRespuestaS = p.getTiempoRespuesta() / 1000.0;
            double tiempoCPUS = p.getTiempoCPU() / 1000.0;

            System.out.println(String.format("%-20s %-20s %-20s %s",
                    p.getNombreProceso(),
                    p.getIdCliente(),
                    String.format("%.2f", penalizacion),
                    String.format("%.2f / %.2f", tiempoRespuestaS, tiempoCPUS)));
        }

        // Promedios
        double promedioPenalizacion = procesos.stream()
                .mapToDouble(Proceso::getPenalizacion)
                .average()
                .orElse(0.0);

        System.out.println("─".repeat(70));
        System.out.println(String.format("%-20s %-20s %-20s",
                "", "PROMEDIO:", String.format("%.2f", promedioPenalizacion)));
        System.out.println("═".repeat(70));
    }

    /**
     * 6. ESTADÍSTICAS POR CLIENTE
     */
    private static void imprimirEstadisticasPorCliente(
            Map<String, PlanificadorFIFO.EstadisticasCliente> estadisticasPorIP,
            List<Proceso> procesosTerminados) {

        System.out.println("\n" + "═".repeat(70));
        System.out.println(centrar("👥 ESTADÍSTICAS POR CLIENTE", 70));
        System.out.println("═".repeat(70));

        for (Map.Entry<String, PlanificadorFIFO.EstadisticasCliente> entry :
                estadisticasPorIP.entrySet()) {

            String ip = entry.getKey();
            PlanificadorFIFO.EstadisticasCliente stats = entry.getValue();

            System.out.println("\n┌" + "─".repeat(68) + "┐");
            System.out.printf("│ 🖥️  CLIENTE: %-56s │%n", stats.ultimoID);
            System.out.printf("│ 🌐 IP: %-61s │%n", ip);
            System.out.println("├" + "─".repeat(68) + "┤");
            System.out.printf("│ 📤 Procesos enviados: %-46d │%n", stats.procesosEnviados);
            System.out.printf("│ ✅ Procesos completados: %-43d │%n", stats.procesosCompletados);

            // Calcular métricas del cliente
            List<Proceso> procesosCliente = procesosTerminados.stream()
                    .filter(p -> p.getIpCliente().equals(ip))
                    .collect(Collectors.toList());

            if (!procesosCliente.isEmpty()) {
                double tiempoEsperaPromedio = procesosCliente.stream()
                        .mapToDouble(p -> p.getTiempoEspera() / 1000.0)
                        .average()
                        .orElse(0.0);

                double penalizacionPromedio = procesosCliente.stream()
                        .mapToDouble(Proceso::getPenalizacion)
                        .average()
                        .orElse(0.0);

                System.out.println("├" + "─".repeat(68) + "┤");
                System.out.printf("│ ⏳ Tiempo de espera promedio: %-36s │%n",
                        String.format("%.2f s", tiempoEsperaPromedio));
                System.out.printf("│ 📊 Penalización promedio: %-40s │%n",
                        String.format("%.2f", penalizacionPromedio));

                // Mostrar procesos del cliente
                System.out.println("├" + "─".repeat(68) + "┤");
                System.out.printf("│ 📋 Procesos: %-55s │%n", "");
                for (Proceso p : procesosCliente) {
                    System.out.printf("│    • %-15s (CPU: %5.2f s, P: %.2f)%-20s │%n",
                            p.getNombreProceso(),
                            p.getTiempoCPU() / 1000.0,
                            p.getPenalizacion(),
                            "");
                }
            }

            System.out.println("└" + "─".repeat(68) + "┘");
        }
    }

    /**
     * 7. ESTADÍSTICAS GLOBALES
     */
    private static void imprimirEstadisticasGlobales(List<Proceso> procesos) {
        System.out.println("\n" + "═".repeat(70));
        System.out.println(centrar("📈 ESTADÍSTICAS GLOBALES", 70));
        System.out.println("═".repeat(70));

        int totalProcesos = procesos.size();

        double tiempoCPUTotal = procesos.stream()
                .mapToDouble(p -> p.getTiempoCPU() / 1000.0)
                .sum();

        double tiempoEsperaTotal = procesos.stream()
                .mapToDouble(p -> p.getTiempoEspera() / 1000.0)
                .sum();

        double tiempoEsperaPromedio = procesos.stream()
                .mapToDouble(p -> p.getTiempoEspera() / 1000.0)
                .average()
                .orElse(0.0);

        double tiempoRespuestaPromedio = procesos.stream()
                .mapToDouble(p -> p.getTiempoRespuesta() / 1000.0)
                .average()
                .orElse(0.0);

        double penalizacionPromedio = procesos.stream()
                .mapToDouble(Proceso::getPenalizacion)
                .average()
                .orElse(0.0);

        double tiempoCPUPromedio = tiempoCPUTotal / totalProcesos;

        // Tiempo total del sistema (desde el primer proceso hasta el último)
        long inicioSistema = procesos.stream()
                .mapToLong(Proceso::getTiempoLlegada)
                .min()
                .orElse(0);

        long finSistema = procesos.stream()
                .mapToLong(Proceso::getTiempoFinalizacion)
                .max()
                .orElse(0);

        double tiempoTotalSistema = (finSistema - inicioSistema) / 1000.0;

        // Calcular throughput
        double throughput = totalProcesos / tiempoTotalSistema;

        System.out.println(String.format("%-40s %s", "Total de procesos:", totalProcesos));
        System.out.println(String.format("%-40s %.2f s", "Tiempo CPU total:", tiempoCPUTotal));
        System.out.println(String.format("%-40s %.2f s", "Tiempo CPU promedio:", tiempoCPUPromedio));
        System.out.println("─".repeat(70));
        System.out.println(String.format("%-40s %.2f s", "Tiempo de espera total:", tiempoEsperaTotal));
        System.out.println(String.format("%-40s %.2f s", "Tiempo de espera promedio:", tiempoEsperaPromedio));
        System.out.println("─".repeat(70));
        System.out.println(String.format("%-40s %.2f s", "Tiempo de respuesta promedio:", tiempoRespuestaPromedio));
        System.out.println(String.format("%-40s %.2f", "Penalización promedio:", penalizacionPromedio));
        System.out.println("─".repeat(70));
        System.out.println(String.format("%-40s %.2f s", "Tiempo total del sistema:", tiempoTotalSistema));
        System.out.println(String.format("%-40s %.3f procesos/s", "Throughput:", throughput));
        System.out.println("═".repeat(70));
    }

    /**
     * Genera el resumen para un cliente individual
     */
    public static void generarResumenCliente(String idCliente, List<Proceso> procesosCliente) {
        System.out.println("\n" + "═".repeat(70));
        System.out.println(centrar("📊 RESUMEN DEL CLIENTE: " + idCliente, 70));
        System.out.println("═".repeat(70));

        if (procesosCliente.isEmpty()) {
            System.out.println("\n⚠️ No se procesaron procesos.\n");
            return;
        }

        System.out.println(String.format("\n✅ Total de procesos completados: %d\n",
                procesosCliente.size()));

        System.out.println(String.format("%-20s %-15s %-15s %-15s",
                "Proceso", "CPU (t)", "Espera (E)", "Penaliz. (P)"));
        System.out.println("─".repeat(70));

        for (Proceso p : procesosCliente) {
            System.out.println(String.format("%-20s %-15s %-15s %-15s",
                    p.getNombreProceso(),
                    String.format("%.2f s", p.getTiempoCPU() / 1000.0),
                    String.format("%.2f s", p.getTiempoEspera() / 1000.0),
                    String.format("%.2f", p.getPenalizacion())));
        }

        double tiempoEsperaPromedio = procesosCliente.stream()
                .mapToDouble(p -> p.getTiempoEspera() / 1000.0)
                .average()
                .orElse(0.0);

        double penalizacionPromedio = procesosCliente.stream()
                .mapToDouble(Proceso::getPenalizacion)
                .average()
                .orElse(0.0);

        System.out.println("─".repeat(70));
        System.out.println(String.format("%-20s %-15s %-15s %-15s",
                "PROMEDIOS:",
                "",
                String.format("%.2f s", tiempoEsperaPromedio),
                String.format("%.2f", penalizacionPromedio)));

        System.out.println("═".repeat(70));
    }

    /**
     * Formatea un timestamp en formato HH:mm:ss.SSS
     */
    private static String formatearTiempo(long timestamp) {
        return java.time.LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(timestamp),
                java.time.ZoneId.systemDefault()
        ).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
    }

    /**
     * Centra un texto en una línea de ancho dado
     */
    private static String centrar(String texto, int ancho) {
        int espacios = (ancho - texto.length()) / 2;
        return " ".repeat(Math.max(0, espacios)) + texto +
                " ".repeat(Math.max(0, ancho - texto.length() - espacios));
    }
}