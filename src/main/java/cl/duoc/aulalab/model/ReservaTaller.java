package cl.duoc.aulalab.model;


    public abstract class ReservaTaller implements Resumible {
        private String codigo;
        private String descripcion;
        private int cantidadSesiones;
        private String estado;
        private Institucion institucion;

        public ReservaTaller(String codigo, String descripcion, int cantidadSesiones, String estado, Institucion institucion) {
            this.codigo = codigo;
            this.descripcion = descripcion;
            this.cantidadSesiones = cantidadSesiones;
            this.estado = (estado == null || estado.isBlank()) ? "Pendiente" : estado;
            this.institucion = institucion;
        }



        public abstract int calcularValor();

        public abstract String getTipo();

        public String getCodigo() {
            return codigo;
        }

        public String getDescripcion() {
            return descripcion;
        }

        public void setDescripcion(String descripcion) {
            this.descripcion = descripcion;
        }

        public int getCantidadSesiones() {
            return cantidadSesiones;
        }

        public void setCantidadSesiones(int cantidadSesiones) {
            this.cantidadSesiones = cantidadSesiones;
        }

        public String getEstado() {
            return estado;
        }

        public void setEstado(String estado) {
            this.estado = estado;
        }

        public Institucion getInstitucion() {
            return institucion;
        }

        public void setInstitucion(Institucion institucion) {
            this.institucion = institucion;
        }
    }


