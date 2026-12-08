package cl.duoc.aulalab.exception;

public class CupoExcedidoException extends ValidacionException {

    private static final long serialVersionUID = 1L;

    private final String tipo;
    private final int maximo;

    public CupoExcedidoException(String tipo, int maximo) {
        super("Límite alcanzado (R3): máximo " + maximo + " solicitudes activas de " + tipo
                + ". Finalice una solicitud de ese tipo antes de agregar otra.");
        this.tipo = tipo;
        this.maximo = maximo;
    }

    public String getTipo() {
        return tipo;
    }

    public int getMaximo() {
        return maximo;
    }
}
