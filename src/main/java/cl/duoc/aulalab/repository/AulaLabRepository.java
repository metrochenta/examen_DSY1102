package cl.duoc.aulalab.repository;

import cl.duoc.aulalab.dao.InstitucionDao;
import cl.duoc.aulalab.dao.ReservaTallerDao;
import cl.duoc.aulalab.model.Institucion;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;
import cl.duoc.aulalab.model.TallerRobotica;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class AulaLabRepository {

    private static final Pattern PATRON_CODIGO_RESERVA = Pattern.compile("^LAB-\\d{4}$");
    private static final Pattern PATRON_CODIGO_INSTITUCION = Pattern.compile("^ENT-\\d{4}$");
    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    private static final int MAX_QUIMICA_ACTIVAS = 10;
    private static final int MAX_ROBOTICA_ACTIVAS = 8;

    private final ReservaTallerDao reservaDao;
    private final InstitucionDao institucionDao;

    public AulaLabRepository(ReservaTallerDao reservaDao, InstitucionDao institucionDao) {
        this.reservaDao = reservaDao;
        this.institucionDao = institucionDao;
    }

    public List<Institucion> listarInstituciones() throws SQLException {
        return institucionDao.listarTodas();
    }

    public void registrarInstitucion(Institucion institucion) throws SQLException {
        validarInstitucion(institucion);

        if (institucionDao.buscarPorCodigo(institucion.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una institución con el código " + institucion.getCodigo() + ".");
        }

        boolean ok = institucionDao.insertar(institucion);
        if (!ok) {
            throw new SQLException("No se pudo guardar la institución en la base de datos.");
        }
    }

    public List<ReservaTaller> listarReservas() throws SQLException {
        return reservaDao.listarTodas();
    }

    public void registrarReserva(ReservaTaller reserva) throws SQLException {
        reserva.setEstado("Pendiente");
        validarReserva(reserva);

        if (reservaDao.buscarPorCodigo(reserva.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una solicitud con el código " + reserva.getCodigo() + ".");
        }

        if (institucionDao.buscarPorCodigo(reserva.getInstitucion().getCodigo()) == null) {
            throw new IllegalArgumentException("La institución seleccionada no existe en la base de datos.");
        }

        validarCupoActivoR3(reserva, null);

        boolean ok = reservaDao.insertar(reserva);
        if (!ok) {
            throw new SQLException("No se pudo registrar la solicitud en la base de datos.");
        }
    }

    public void actualizarReserva(ReservaTaller reserva) throws SQLException {
        validarReserva(reserva);

        ReservaTaller existente = reservaDao.buscarPorCodigo(reserva.getCodigo());
        if (existente == null) {
            throw new IllegalArgumentException("No existe una solicitud con el código " + reserva.getCodigo() + ".");
        }

        if (institucionDao.buscarPorCodigo(reserva.getInstitucion().getCodigo()) == null) {
            throw new IllegalArgumentException("La institución seleccionada no existe en la base de datos.");
        }

        validarCupoActivoR3(reserva, reserva.getCodigo());

        boolean ok = reservaDao.actualizar(reserva);
        if (!ok) {
            throw new SQLException("No se pudo actualizar la solicitud en la base de datos.");
        }
    }

    public void eliminarReserva(String codigo) throws SQLException {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar una solicitud para eliminar.");
        }

        boolean ok = reservaDao.eliminar(codigo);
        if (!ok) {
            throw new SQLException("No se encontró la solicitud para eliminar.");
        }
    }


    public List<ReservaTaller> buscar(String texto) throws SQLException {
        return buscar(texto, "Todos");
    }

    public List<ReservaTaller> buscar(String texto, String tipoFiltro) throws SQLException {
        List<ReservaTaller> todas = reservaDao.listarTodas();
        List<ReservaTaller> resultado = new ArrayList<>();

        String filtroTexto = (texto == null) ? "" : texto.trim().toLowerCase();
        String filtroTipo = (tipoFiltro == null || tipoFiltro.isBlank()) ? "Todos" : tipoFiltro;

        for (ReservaTaller r : todas) {
            boolean coincideTipo = filtroTipo.equals("Todos") || r.getTipo().equals(filtroTipo);
            boolean coincideTexto = filtroTexto.isEmpty()
                    || r.getCodigo().toLowerCase().contains(filtroTexto)
                    || r.getInstitucion().getNombre().toLowerCase().contains(filtroTexto);

            if (coincideTipo && coincideTexto) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    public int calcularValorTotal(List<ReservaTaller> reservas) {
        int total = 0;
        for (ReservaTaller r : reservas) {
            total += r.calcularValor();
        }
        return total;
    }


    private void validarInstitucion(Institucion inst) {
        if (inst == null) {
            throw new IllegalArgumentException("Los datos de la institución son obligatorios.");
        }
        if (inst.getCodigo() == null || !PATRON_CODIGO_INSTITUCION.matcher(inst.getCodigo().trim()).matches()) {
            throw new IllegalArgumentException("El código de institución debe tener formato ENT-0001.");
        }
        if (inst.getNombre() == null || inst.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la institución es obligatorio.");
        }
        if (inst.getCorreo() == null || !PATRON_CORREO.matcher(inst.getCorreo().trim()).matches()) {
            throw new IllegalArgumentException("El correo de la institución no tiene un formato válido.");
        }
    }

    private void validarReserva(ReservaTaller r) {
        if (r == null) {
            throw new IllegalArgumentException("La solicitud no puede ser nula.");
        }
        if (r.getCodigo() == null || !PATRON_CODIGO_RESERVA.matcher(r.getCodigo().trim()).matches()) {
            throw new IllegalArgumentException("El código de solicitud debe tener formato LAB-0001.");
        }
        if (r.getDescripcion() == null || r.getDescripcion().isBlank()) {
            throw new IllegalArgumentException("La descripción de la solicitud es obligatoria.");
        }
        if (r.getCantidadSesiones() < 1 || r.getCantidadSesiones() > 100) {
            throw new IllegalArgumentException("La cantidad de sesiones debe estar entre 1 y 100.");
        }
        if (r.getInstitucion() == null) {
            throw new IllegalArgumentException("Debe asociar una institución a la solicitud.");
        }
        if (!List.of("Pendiente", "En proceso", "Finalizada").contains(r.getEstado())) {
            throw new IllegalArgumentException("Estado inválido. Use: Pendiente, En proceso o Finalizada.");
        }

        if (r instanceof TallerQuimica q) {
            if (q.getParticipantes() < 1 || q.getParticipantes() > 500) {
                throw new IllegalArgumentException("Los participantes de TallerQuimica deben estar entre 1 y 500.");
            }
            if (q.getNivel() == null || (!q.getNivel().equalsIgnoreCase("inicial") && !q.getNivel().equalsIgnoreCase("avanzado"))) {
                throw new IllegalArgumentException("El nivel de TallerQuimica debe ser 'inicial' o 'avanzado'.");
            }
        } else if (r instanceof TallerRobotica rob) {
            if (rob.getKit() == null || (!rob.getKit().equalsIgnoreCase("básico") && !rob.getKit().equalsIgnoreCase("basico") && !rob.getKit().equalsIgnoreCase("completo"))) {
                throw new IllegalArgumentException("El kit de TallerRobotica debe ser 'básico' o 'completo'.");
            }
            if (rob.getModalidad() == null || (!rob.getModalidad().equalsIgnoreCase("guiada") && !rob.getModalidad().equalsIgnoreCase("autónoma") && !rob.getModalidad().equalsIgnoreCase("autonoma"))) {
                throw new IllegalArgumentException("La modalidad de TallerRobotica debe ser 'guiada' o 'autónoma'.");
            }
        }
    }

    private void validarCupoActivoR3(ReservaTaller reserva, String codigoAExcluir) throws SQLException {
        if ("Finalizada".equals(reserva.getEstado())) {
            return;
        }

        List<ReservaTaller> todas = reservaDao.listarTodas();
        int activasMismoTipo = 0;

        for (ReservaTaller r : todas) {
            if (codigoAExcluir != null && r.getCodigo().equals(codigoAExcluir)) {
                continue;
            }
            if (!"Finalizada".equals(r.getEstado()) && r.getTipo().equals(reserva.getTipo())) {
                activasMismoTipo++;
            }
        }

        if ("TallerQuimica".equals(reserva.getTipo()) && activasMismoTipo >= MAX_QUIMICA_ACTIVAS) {
            throw new IllegalArgumentException("Límite alcanzado (R3): máximo " + MAX_QUIMICA_ACTIVAS + " solicitudes activas de TallerQuimica.");
        }
        if ("TallerRobotica".equals(reserva.getTipo()) && activasMismoTipo >= MAX_ROBOTICA_ACTIVAS) {
            throw new IllegalArgumentException("Límite alcanzado (R3): máximo " + MAX_ROBOTICA_ACTIVAS + " solicitudes activas de TallerRobotica.");
        }
    }
}
//git add src/main/java/cl/duoc/aulalab/repository/AulaLabRepository.java
//git commit -m "feat(repository): implementar AulaLabRepository con validaciones, sobrecarga de busqueda y regla R3"
//git checkout main
//git merge feature/base-datos
