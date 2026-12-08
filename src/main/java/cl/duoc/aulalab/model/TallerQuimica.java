package cl.duoc.aulalab.model;

public class TallerQuimica extends ReservaTaller {
    private static final int TARIFA_INICIAL = 50;
    private static final int TARIFA_AVANZADO = 150;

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
        // "avanzado".equalsIgnoreCase(nivel) no falla si nivel viene null
        int tarifa = "avanzado".equalsIgnoreCase(nivel) ? TARIFA_AVANZADO : TARIFA_INICIAL;
        return getCantidadSesiones() * participantes * tarifa;
    }

    @Override
    public String getTipo() {
        return "TallerQuimica";
    }

    @Override
    public String obtenerResumen() {
        String nombreInst = getInstitucion() != null ? getInstitucion().getNombre() : "Sin institución";
        return getCodigo() + " [Química] - " + getDescripcion()
                + " | Institución: " + nombreInst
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
