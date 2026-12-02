package cl.duoc.aulalab.model;

public class TallerRobotica extends ReservaTaller {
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
        int tarifaKit = kit.equalsIgnoreCase("completo") ? 3500 : 2000;
        int recargoModalidad = (modalidad.equalsIgnoreCase("autónoma") || modalidad.equalsIgnoreCase("autonoma")) ? 500 : 0;
        return getCantidadSesiones() * (tarifaKit + recargoModalidad);
    }

    @Override
    public String getTipo() {
        return "TallerRobotica";
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " [Robótica] - " + getDescripcion()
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
