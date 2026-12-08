package cl.duoc.aulalab.repository;

import cl.duoc.aulalab.dao.InstitucionDao;
import cl.duoc.aulalab.dao.ReservaTallerDao;
import cl.duoc.aulalab.exception.CupoExcedidoException;
import cl.duoc.aulalab.exception.ValidacionException;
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
    private static final Pattern PATRON_CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[a-zA-Z]{2,}$");

    private static final List<String> ESTADOS = List.of("Pendiente", "En proceso", "Finalizada");
    private static final String FINALIZADA = "Finalizada";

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
        validarInstitucionNueva(institucion);
        if (!institucionDao.insertar(institucion)) {
            throw new SQLException("No se pudo guardar la institución en la base de datos.");
        }
    }


    public List<ReservaTaller> listarReservas() throws SQLException {
        return reservaDao.listarTodas();
    }

    public void registrarReserva(ReservaTaller reserva) throws SQLException {
        registrarReserva(reserva, false);
    }


    public void registrarReserva(ReservaTaller reserva, boolean institucionNueva) throws SQLException {
        if (reserva == null) {
            throw new ValidacionException("La solicitud no puede ser nula.");
        }
        reserva.setEstado("Pendiente");
        validarReserva(reserva);
        validarInstitucionDeLaReserva(reserva, institucionNueva);

        if (reservaDao.buscarPorCodigo(reserva.getCodigo()) != null) {
            throw new ValidacionException("Ya existe una solicitud con el código " + reserva.getCodigo() + ".");
        }
        validarCupoActivoR3(reserva, null);

        boolean ok = institucionNueva
                ? reservaDao.insertarConInstitucionNueva(reserva)
                : reservaDao.insertar(reserva);
        if (!ok) {
            throw new SQLException("No se pudo registrar la solicitud en la base de datos.");
        }
    }

    public void actualizarReserva(ReservaTaller reserva) throws SQLException {
        actualizarReserva(reserva, false);
    }

    public void actualizarReserva(ReservaTaller reserva, boolean institucionNueva) throws SQLException {
        validarReserva(reserva);
        validarInstitucionDeLaReserva(reserva, institucionNueva);

        if (reservaDao.buscarPorCodigo(reserva.getCodigo()) == null) {
            throw new ValidacionException("No existe una solicitud con el código " + reserva.getCodigo() + ".");
        }
        validarCupoActivoR3(reserva, reserva.getCodigo());

        boolean ok = institucionNueva
                ? reservaDao.actualizarConInstitucionNueva(reserva)
                : reservaDao.actualizar(reserva);
        if (!ok) {
            throw new SQLException("No se pudo actualizar la solicitud en la base de datos.");
        }
    }

    public void eliminarReserva(String codigo) throws SQLException {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("Debe seleccionar una solicitud para eliminar.");
        }
        if (!reservaDao.eliminar(codigo)) {
            throw new SQLException("No se encontró la solicitud " + codigo + " para eliminar.");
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
            String nombreInstitucion = (r.getInstitucion() != null && r.getInstitucion().getNombre() != null)
                    ? r.getInstitucion().getNombre().toLowerCase()
                    : "";
            boolean coincideTipo = filtroTipo.equals("Todos") || r.getTipo().equals(filtroTipo);
            boolean coincideTexto = filtroTexto.isEmpty()
                    || r.getCodigo().toLowerCase().contains(filtroTexto)
                    || nombreInstitucion.contains(filtroTexto);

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


    private void validarInstitucionDeLaReserva(ReservaTaller reserva, boolean institucionNueva) throws SQLException {
        if (institucionNueva) {
            validarInstitucionNueva(reserva.getInstitucion());
        } else {
            String codigoInst = reserva.getInstitucion().getCodigo();
            if (codigoInst == null || codigoInst.isBlank() || institucionDao.buscarPorCodigo(codigoInst) == null) {
                throw new ValidacionException("La institución seleccionada no existe en la base de datos.");
            }
        }
    }

    private void validarInstitucionNueva(Institucion inst) throws SQLException {
        validarInstitucion(inst);
        if (institucionDao.buscarPorCodigo(inst.getCodigo()) != null) {
            throw new ValidacionException("Ya existe una institución con el código " + inst.getCodigo()
                    + ". Selecciónela de la lista en lugar de registrarla de nuevo.");
        }
    }

    private void validarInstitucion(Institucion inst) {
        if (inst == null) {
            throw new ValidacionException("Los datos de la institución son obligatorios.");
        }
        if (inst.getCodigo() == null || !PATRON_CODIGO_INSTITUCION.matcher(inst.getCodigo()).matches()) {
            throw new ValidacionException("El código de institución debe tener formato ENT-0001 (ENT- y 4 dígitos).");
        }
        if (inst.getNombre() == null || inst.getNombre().isBlank()) {
            throw new ValidacionException("El nombre de la institución es obligatorio.");
        }
        if (inst.getCorreo() == null || !PATRON_CORREO.matcher(inst.getCorreo()).matches()) {
            throw new ValidacionException("El correo de la institución no tiene un formato válido (ej: contacto@colegio.cl).");
        }
    }

    private void validarReserva(ReservaTaller r) {
        if (r == null) {
            throw new ValidacionException("La solicitud no puede ser nula.");
        }
        if (r.getCodigo() == null || !PATRON_CODIGO_RESERVA.matcher(r.getCodigo()).matches()) {
            throw new ValidacionException("El código de solicitud debe tener formato LAB-0001 (LAB- y 4 dígitos).");
        }
        if (r.getDescripcion() == null || r.getDescripcion().isBlank()) {
            throw new ValidacionException("La descripción de la solicitud es obligatoria.");
        }
        if (r.getCantidadSesiones() < 1 || r.getCantidadSesiones() > 100) {
            throw new ValidacionException("La cantidad de sesiones debe estar entre 1 y 100.");
        }
        if (r.getInstitucion() == null) {
            throw new ValidacionException("Debe asociar una institución a la solicitud.");
        }
        if (!ESTADOS.contains(r.getEstado())) {
            throw new ValidacionException("Estado inválido. Use: Pendiente, En proceso o Finalizada.");
        }

        if (r instanceof TallerQuimica q) {
            if (q.getParticipantes() < 1 || q.getParticipantes() > 500) {
                throw new ValidacionException("Los participantes de TallerQuimica deben estar entre 1 y 500.");
            }
            if (!"inicial".equals(q.getNivel()) && !"avanzado".equals(q.getNivel())) {
                throw new ValidacionException("El nivel de TallerQuimica debe ser 'inicial' o 'avanzado'.");
            }
        } else if (r instanceof TallerRobotica rob) {
            if (!"básico".equals(rob.getKit()) && !"completo".equals(rob.getKit())) {
                throw new ValidacionException("El kit de TallerRobotica debe ser 'básico' o 'completo'.");
            }
            if (!"guiada".equals(rob.getModalidad()) && !"autónoma".equals(rob.getModalidad())) {
                throw new ValidacionException("La modalidad de TallerRobotica debe ser 'guiada' o 'autónoma'.");
            }
        }
    }

    private void validarCupoActivoR3(ReservaTaller reserva, String codigoAExcluir) throws SQLException {
        if (FINALIZADA.equals(reserva.getEstado())) {
            return; // una solicitud finalizada no ocupa cupo
        }

        int activasMismoTipo = 0;
        for (ReservaTaller r : reservaDao.listarTodas()) {
            if (r.getCodigo().equals(codigoAExcluir)) {
                continue; // en edición no me cuento a mí misma
            }
            if (!FINALIZADA.equals(r.getEstado()) && r.getTipo().equals(reserva.getTipo())) {
                activasMismoTipo++;
            }
        }

        int maximo = (reserva instanceof TallerQuimica) ? MAX_QUIMICA_ACTIVAS : MAX_ROBOTICA_ACTIVAS;
        if (activasMismoTipo >= maximo) {
            throw new CupoExcedidoException(reserva.getTipo(), maximo);
        }
    }
}
