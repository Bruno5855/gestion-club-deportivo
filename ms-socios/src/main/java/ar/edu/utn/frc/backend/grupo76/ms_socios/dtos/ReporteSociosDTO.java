package ar.edu.utn.frc.backend.grupo76.ms_socios.dtos;

public record ReporteSociosDTO(long totalSuscriptos, Detalle activos, Detalle inactivos, Detalle suspendidos) {
    public record Detalle(long cantidad, double porcentaje) {}
}