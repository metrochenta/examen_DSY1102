package cl.duoc.aulalab;

import cl.duoc.aulalab.model.Institucion;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;
import cl.duoc.aulalab.model.TallerRobotica;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculoValorTest {

    private final Institucion institucion = new Institucion("ENT-0001", "Liceo de Prueba", "prueba@liceo.cl");

    @Test
    void quimicaAvanzadoDosSesionesDiezParticipantes() {
        ReservaTaller r = new TallerQuimica("LAB-0001", "Prueba", 2, null, institucion, 10, "avanzado");
        assertEquals(3000, r.calcularValor());
    }

    @Test
    void roboticaCompletoAutonomaTresSesiones() {
        ReservaTaller r = new TallerRobotica("LAB-0002", "Prueba", 3, null, institucion, "completo", "autónoma");
        assertEquals(12000, r.calcularValor());
    }

    @Test
    void sumaPolimorficaSobreColeccionDeSubtipos() {
        List<ReservaTaller> lista = List.of(
                new TallerQuimica("LAB-0001", "Prueba", 2, null, institucion, 10, "avanzado"),
                new TallerRobotica("LAB-0002", "Prueba", 3, null, institucion, "completo", "autónoma"));
        int total = 0;
        for (ReservaTaller r : lista) {
            total += r.calcularValor();
        }
        assertEquals(15000, total);
    }

    @Test
    void solicitudNuevaPartePendiente() {
        ReservaTaller r = new TallerQuimica("LAB-0003", "Prueba", 1, null, institucion, 1, "inicial");
        assertEquals("Pendiente", r.getEstado());
    }
}
