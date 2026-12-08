package cl.duoc.aulalab.model;



    public class Institucion {
        private final String codigo;
        private String nombre;
        private String correo;

        public Institucion(String codigo, String nombre, String correo) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.correo = correo;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public String getCorreo() {
            return correo;
        }

        public void setCorreo(String correo) {
            this.correo = correo;
        }

        @Override
        public String toString() {
            return codigo + " - " + nombre;
        }
    }
