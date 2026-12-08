package cl.duoc.aulalab.model;

public class TallerRobotica extends ReservaTaller {
    private static final int TARIFA_KIT_BASICO = 2000;
    private static final int TARIFA_KIT_COMPLETO = 3500;
    private static final int RECARGO_GUIADA = 0;
    private static final int RECARGO_AUTONOMA = 500;

    private String kit;
    private String modalidad;

    public TallerRobotica(String codigo, String descripcion, int cantidadSesiones, String estado,
                          Institucion institucion, String kit, String modalidad) {
        super(codigo, descripcion, cantidadSesiones, estado, institucion);
        this.kit = kit;
        this.modalidad = modalidad;
    }

    @Override
    public int calcularValor() {
        int tarifaKit = "completo".equalsIgnoreCase(kit) ? TARIFA_KIT_COMPLETO : TARIFA_KIT_BASICO;
        boolean autonoma = "autónoma".equalsIgnoreCase(modalidad) || "autonoma".equalsIgnoreCase(modalidad);
        int recargo = autonoma ? RECARGO_AUTONOMA : RECARGO_GUIADA;
        return getCantidadSesiones() * (tarifaKit + recargo);
    }

    @Override
    public String getTipo() {
        return "TallerRobotica";
    }

    @Override
    public String obtenerResumen() {
        String nombreInst = getInstitucion() != null ? getInstitucion().getNombre() : "Sin institución";
        return getCodigo() + " [Robótica] - " + getDescripcion()
                + " | Institución: " + nombreInst
                + " | Sesiones: " + getCantidadSesiones()
                + " | Kit: " + kit
                + " | Modalidad: " + modalidad
                + " | Total: $" + calcularValor();
    }

    public String getKit() {
        return kit;
    }

    public void setKit(String kit) {
        this.kit = kit;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        this.modalidad = modalidad;
    }
}
