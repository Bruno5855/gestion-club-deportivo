package ar.edu.utn.frc.backend.grupo76.ms_agendas.enums;

public enum Mes {
    ENERO(1, "ENERO"),
    FEBRERO(2, "FEBRERO"),
    MARZO(3, "MARZO"),
    ABRIL(4, "ABRIL"),
    MAYO(5, "MAYO"),
    JUNIO(6, "JUNIO"),
    JULIO(7, "JULIO"),
    AGOSTO(8, "AGOSTO"),
    SEPTIEMBRE(9, "SEPTIEMBRE"),
    OCTUBRE(10, "OCTUBRE"),
    NOVIEMBRE(11, "NOVIEMBRE"),
    DICIEMBRE(12, "DICIEMBRE");

    private final int numero;
    private final String nombre;

    Mes(int numero, String nombre) {
        this.numero = numero;
        this.nombre = nombre;
    }

    public int getNumero() {
        return numero;
    }

    public String getNombre() {
        return nombre;
    }
}
    
