package cl.duoc.aulalab;

import cl.duoc.aulalab.dao.InstitucionDao;
import cl.duoc.aulalab.dao.ReservaTallerDao;
import cl.duoc.aulalab.exception.CupoExcedidoException;
import cl.duoc.aulalab.exception.ValidacionException;
import cl.duoc.aulalab.model.Institucion;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;
import cl.duoc.aulalab.model.TallerRobotica;
import cl.duoc.aulalab.repository.AulaLabRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AulaLabRepositoryTest {

    private InMemoryInstitucionDao institucionDao;
    private InMemoryReservaDao reservaDao;
    private AulaLabRepository repository;
    private Institucion instBase;

    @BeforeEach
    void setUp() {
        institucionDao = new InMemoryInstitucionDao();
        reservaDao = new InMemoryReservaDao(institucionDao);
        repository = new AulaLabRepository(reservaDao, institucionDao);
        instBase = new Institucion("ENT-0001", "Liceo Científico Sur", "contacto@liceosur.cl");
        institucionDao.datos.put(instBase.getCodigo(), instBase);
    }

    @Test
    void registrarConInstitucionNuevaLaGuardaUnaSolaVez() throws SQLException {
        Institucion nueva = new Institucion("ENT-0002", "Colegio Norte", "info@colegionorte.cl");
        ReservaTaller reserva = new TallerQuimica("LAB-0001", "Ácido-base", 2, null, nueva, 10, "avanzado");

        repository.registrarReserva(reserva, true);

        assertEquals(1, institucionDao.datos.size() - 1);
        assertNotNull(institucionDao.buscarPorCodigo("ENT-0002"));
        assertNotNull(reservaDao.buscarPorCodigo("LAB-0001"));
    }

    @Test
    void rechazaCodigoInvalidoYDuplicado() throws SQLException {
        ReservaTaller invalida = new TallerQuimica("COD-1", "Prueba", 2, null, instBase, 5, "inicial");
        assertThrows(ValidacionException.class, () -> repository.registrarReserva(invalida));

        ReservaTaller valida = new TallerQuimica("LAB-0001", "Prueba", 2, null, instBase, 5, "inicial");
        repository.registrarReserva(valida);

        ReservaTaller duplicada = new TallerRobotica("LAB-0001", "Otra", 1, null, instBase, "básico", "guiada");
        assertThrows(ValidacionException.class, () -> repository.registrarReserva(duplicada));
    }

    @Test
    void respetaCupoMaximoR3QuimicaYRoboticaExcluyendoFinalizadas() throws SQLException {
        for (int i = 1; i <= 10; i++) {
            String cod = String.format("LAB-%04d", i);
            repository.registrarReserva(new TallerQuimica(cod, "Quimica " + i, 1, "Pendiente", instBase, 5, "inicial"));
        }

        ReservaTaller undecima = new TallerQuimica("LAB-0011", "Exceso", 1, "Pendiente", instBase, 5, "inicial");
        assertThrows(CupoExcedidoException.class, () -> repository.registrarReserva(undecima));

        // Finalizar una permite editar la existente y liberar un cupo activo
        ReservaTaller primera = reservaDao.buscarPorCodigo("LAB-0001");
        primera.setEstado("Finalizada");
        repository.actualizarReserva(primera);

        repository.registrarReserva(undecima);
        assertNotNull(reservaDao.buscarPorCodigo("LAB-0011"));

        for (int i = 1; i <= 8; i++) {
            String cod = String.format("LAB-%04d", 100 + i);
            repository.registrarReserva(new TallerRobotica(cod, "Robotica " + i, 1, "Pendiente", instBase, "básico", "guiada"));
        }
        ReservaTaller novenaRob = new TallerRobotica("LAB-0109", "Exceso Rob", 1, "Pendiente", instBase, "básico", "guiada");
        assertThrows(CupoExcedidoException.class, () -> repository.registrarReserva(novenaRob));
    }

    @Test
    void busquedaSobrecargadaCombinaTextoYTipoI3() throws SQLException {
        Institucion otra = new Institucion("ENT-0002", "Instituto Austral", "hola@austral.cl");
        institucionDao.datos.put(otra.getCodigo(), otra);

        repository.registrarReserva(new TallerQuimica("LAB-0001", "Q1", 2, null, instBase, 10, "avanzado"));
        repository.registrarReserva(new TallerRobotica("LAB-0002", "R1", 3, null, otra, "completo", "autónoma"));

        assertEquals(2, repository.buscar("").size());
        assertEquals(1, repository.buscar("Austral").size());
        assertEquals(1, repository.buscar("", "TallerQuimica").size());
        assertEquals(0, repository.buscar("Austral", "TallerQuimica").size());
        assertEquals(1, repository.buscar("Austral", "TallerRobotica").size());
    }

    private static class InMemoryInstitucionDao implements InstitucionDao {
        final Map<String, Institucion> datos = new LinkedHashMap<>();

        @Override
        public List<Institucion> listarTodas() {
            return new ArrayList<>(datos.values());
        }

        @Override
        public Institucion buscarPorCodigo(String codigo) {
            return datos.get(codigo);
        }

        @Override
        public boolean insertar(Institucion institucion) {
            datos.put(institucion.getCodigo(), institucion);
            return true;
        }
    }

    private static class InMemoryReservaDao implements ReservaTallerDao {
        private final Map<String, ReservaTaller> datos = new LinkedHashMap<>();
        private final InMemoryInstitucionDao institucionDao;

        InMemoryReservaDao(InMemoryInstitucionDao institucionDao) {
            this.institucionDao = institucionDao;
        }

        @Override
        public List<ReservaTaller> listarTodas() {
            return new ArrayList<>(datos.values());
        }

        @Override
        public ReservaTaller buscarPorCodigo(String codigo) {
            return datos.get(codigo);
        }

        @Override
        public boolean insertar(ReservaTaller reserva) {
            datos.put(reserva.getCodigo(), reserva);
            return true;
        }

        @Override
        public boolean actualizar(ReservaTaller reserva) {
            if (!datos.containsKey(reserva.getCodigo())) return false;
            datos.put(reserva.getCodigo(), reserva);
            return true;
        }

        @Override
        public boolean eliminar(String codigo) {
            return datos.remove(codigo) != null;
        }

        @Override
        public boolean insertarConInstitucionNueva(ReservaTaller reserva) {
            institucionDao.insertar(reserva.getInstitucion());
            return insertar(reserva);
        }

        @Override
        public boolean actualizarConInstitucionNueva(ReservaTaller reserva) {
            institucionDao.insertar(reserva.getInstitucion());
            return actualizar(reserva);
        }
    }
}
