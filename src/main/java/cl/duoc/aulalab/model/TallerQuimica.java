package cl.duoc.aulalab.model;

public class TallerQuimica extends ReservaTaller {
    private int participantes;
    private String nivel;

    public TallerQuimica(String codigo, String descripcion, int cantidadSesiones,
                         String estado, Institucion institucion, int participantes, String nivel) {
        super(codigo, descripcion, cantidadSesiones, estado, institucion);
        this.participantes = participantes;
        this.nivel = nivel;
    }

    @Override
    public int calcularValor() {
        int tarifa = nivel.equalsIgnoreCase("avanzado") ? 150 : 50;
        return getCantidadSesiones() * participantes * tarifa;
    }

    @Override
    public String getTipo() {
        return "TallerQuimica";
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " [Química] - " + getDescripcion()
                + " | Sesiones: " + getCantidadSesiones()
                + " | Participantes: " + participantes
                + " | Nivel: " + nivel
                + " | Total: $" + calcularValor();
    }

    public int getParticipantes() {
        return participantes;
    }

    public void setParticipantes(int participantes) {
        this.participantes = participantes;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }
}
