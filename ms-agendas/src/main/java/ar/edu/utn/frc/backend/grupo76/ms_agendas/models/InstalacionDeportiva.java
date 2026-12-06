package ar.edu.utn.frc.backend.grupo76.ms_agendas.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.PronosticoHorarioDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.ValidacionClimaticaDTO;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "INSTALACIONES_DEPORTIVAS")
@Inheritance(strategy = InheritanceType.JOINED)
@Data
public abstract class InstalacionDeportiva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String nombre;

    private Boolean techada;

    private Boolean cerrada = false;

    @OneToMany(mappedBy = "instalacionDeportiva")
    private List<Turno> turnos;

    @OneToMany(mappedBy = "instalacionDeportiva")
    private List<DefinicionAgenda> definicionesAgendas;

    @OneToMany(mappedBy = "instalacionDeportiva")
    private List<Agenda> agendas;

    public DefinicionAgenda getDefinicionAgendaVigente() {
        return definicionesAgendas.stream()
                .filter(DefinicionAgenda::getVigente)
                .findFirst()
                .orElse(null);
    }

    public boolean estaDisponibleDefinicion(String diaSemana, LocalTime horaInicio, LocalTime horaFin,
            Integer idDeporte) {
        DefinicionAgenda definicionAgendaVigente = getDefinicionAgendaVigente();
        if (definicionAgendaVigente == null) {
            return false; // No hay definición de agenda vigente
        }
        return definicionAgendaVigente.estaDisponibleDefinicion(diaSemana, horaInicio, horaFin);
    }

    public boolean estaDisponible(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Integer idDeporte) {
        // buscar agenda del mes y año actual
        Agenda agenda = agendas.stream()
                .filter(a -> a.getAnio() == fecha.getYear() && a.getMes().getNumero() == fecha.getMonthValue())
                .findFirst()
                .orElse(null);
        if (agenda == null) {
            return false; // No hay agenda para el mes y año especificado
        }
        return agenda.estaDisponible(fecha, horaInicio, horaFin);
    }

    public ValidacionClimaticaDTO validarSoportaClima(PronosticoHorarioDTO request) {
        
        if (request == null
                || request.getPrecipitacionMm() == null
                || request.getVientoKmh() == null
                || request.getRafagasKmh() == null
                || request.getSensacionTermicaC() == null
                || request.getCodigoMetereologico() == null) {

            throw new ReglaDeNegocioException(
                    "Los datos del pronóstico climático están incompletos.");
        }

        List<String> motivos = new ArrayList<>();

        // Lluvia: solamente afecta instalaciones no techadas.
        if (!Boolean.TRUE.equals(this.getTechada())
                && request.getPrecipitacionMm() >= 3.0) {

            motivos.add("Precipitación elevada: "
                    + request.getPrecipitacionMm() + " mm.");
        }

        // Viento: afecta instalaciones que no están cerradas.
        if (!Boolean.TRUE.equals(this.getCerrada())
                && request.getVientoKmh() >= 40.0) {

            motivos.add("Viento fuerte: "
                    + request.getVientoKmh() + " km/h.");
        }

        // Ráfagas: afectan instalaciones que no están cerradas.
        if (!Boolean.TRUE.equals(this.getCerrada())
                && request.getRafagasKmh() >= 55.0) {

            motivos.add("Ráfagas fuertes: "
                    + request.getRafagasKmh() + " km/h.");
        }

        // Sensación térmica: afecta todas las instalaciones.
        if (request.getSensacionTermicaC() >= 20.0) {
            motivos.add("Sensación térmica elevada: "
                    + request.getSensacionTermicaC() + " °C.");
        }

        // Tormenta eléctrica: solamente se considera protegida una instalación que sea techada y cerrada.
        int codigo = request.getCodigoMetereologico().intValue();

        boolean tormentaElectrica = codigo == 95 || codigo == 96 || codigo == 97 || codigo == 99;

        if (tormentaElectrica
                && !(Boolean.TRUE.equals(this.getTechada())
                        && Boolean.TRUE.equals(this.getCerrada()))) {

            motivos.add("Tormenta eléctrica prevista.");
        }

        ValidacionClimaticaDTO resultado = new ValidacionClimaticaDTO();

        resultado.setCompatible(motivos.isEmpty());
        resultado.setMotivos(motivos);

        return resultado;
    }

}
